#!/usr/bin/env python3
"""
Tail chat log files (Java log4j2 chat.user_message → logs/chat/chat-message*.log)
and send new lines to Telegram. Offsets persist across restarts (STATE_PATH).

Env:
  TELEGRAM_BOT_TOKEN   — required to send (otherwise idle)
  TELEGRAM_CHAT_ID     — required to send (group/user id)
  CHAT_LOG_DIR         — default logs/chat
  STATE_PATH           — default .telegram_watcher_offsets.json
  NOTIFY_RECEIVE_VALUES — After parsing JSON in each log line, send Telegram only if "receive" matches:
                          - Single code: "0" or "1" (chat-java uses 0/1 for direction).
                          - List: "0,1" for both directions.
                          - "all" or "*": any numeric receive.
  NOTIFY_WHEN_NO_RECEIVE — "1" to Telegram when JSON has no "receive" key (default "0")
  INCLUDE_NON_JSON     — "1" to send lines that are not JSON after the marker (default "0")
  TELEGRAM_API_URL     — override base (default https://api.telegram.org)
  LOG_POLL_INTERVAL_SEC — If > 0, re-read all *.log files on this interval in seconds (default 2).
                          Needed on Docker Desktop for Windows: bind-mounted logs often do not emit
                          inotify events in the container, so watchdog alone misses new lines. Use 0
                          to disable polling and rely on filesystem events only.
  TELEGRAM_MESSAGE_FORMAT — "human" (default): short labeled text from chat JSON. "raw": full JSON blob.
"""

from __future__ import annotations

import json
import os
import sys
import threading
import time
from pathlib import Path
from typing import Any, Dict, Optional, Set

import requests
from watchdog.events import FileSystemEventHandler
from watchdog.observers import Observer

# Matches log4j2 PatternLayout: "... chat - %m%n"
_LOG4J_CHAT_MARKER = " chat - "

_TELEGRAM_TEXT_MAX = 3900  # stay under 4096 with ellipsis


def _env_bool(name: str, default: bool = False) -> bool:
    v = os.environ.get(name, "").strip().lower()
    if not v:
        return default
    return v in ("1", "true", "yes", "on")


def _parse_receive_filter() -> Optional[Set[int]]:
    """
    None = notify all JSON lines regardless of receive.
    Empty set should not happen; treat as None.
    """
    raw = os.environ.get("NOTIFY_RECEIVE_VALUES", "0").strip()
    if raw.lower() in ("", "all", "*"):
        return None
    out: Set[int] = set()
    for part in raw.split(","):
        part = part.strip()
        if not part:
            continue
        out.add(int(part, 10))
    return out if out else None


def _load_state(path: Path) -> Dict[str, int]:
    if not path.is_file():
        return {}
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
        if isinstance(data, dict):
            return {str(k): int(v) for k, v in data.items() if isinstance(v, (int, float))}
    except (OSError, ValueError, TypeError):
        pass
    return {}


def _save_state(path: Path, state: Dict[str, int]) -> None:
    try:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps(state, indent=0, sort_keys=True), encoding="utf-8")
    except OSError as e:
        print(f"[state] write failed: {e}", file=sys.stderr)


def _extract_payload(line: str) -> Optional[str]:
    line = line.rstrip("\r\n")
    if not line.strip():
        return None
    if _LOG4J_CHAT_MARKER in line:
        return line.rsplit(_LOG4J_CHAT_MARKER, 1)[-1].strip()
    s = line.strip()
    if s.startswith("{"):
        return s
    return None


def _should_notify(
    payload: str,
    receive_filter: Optional[Set[int]],
    when_no_receive: bool,
    include_non_json: bool,
) -> bool:
    try:
        obj: Any = json.loads(payload)
    except json.JSONDecodeError:
        return include_non_json

    if not isinstance(obj, dict):
        return include_non_json

    if "receive" not in obj:
        return when_no_receive

    rec = obj.get("receive")
    try:
        rec_int = int(rec)
    except (TypeError, ValueError):
        return when_no_receive

    if receive_filter is None:
        return True
    return rec_int in receive_filter


def _truncate_telegram(s: str) -> str:
    if len(s) <= _TELEGRAM_TEXT_MAX:
        return s
    return s[: _TELEGRAM_TEXT_MAX - 1] + "…"


def _short_sender_id(cust: Any, uid: Any, csid: Any) -> str:
    """Prefer customerId, else uid, else csid; shorten long tokens (e.g. UUIDs)."""
    for v in (cust, uid):
        if v is not None and str(v).strip():
            s = str(v).strip()
            if len(s) > 24:
                return s[:8] + "…"
            return s
    if csid is not None and str(csid).strip() not in ("", "0"):
        return str(csid).strip()
    return "?"


def _format_chat_json_human(obj: Dict[str, Any]) -> str:
    """CS alert: customer/staff headline, message body, From (name or id)."""
    rec = obj.get("receive")
    try:
        ri = int(rec)
    except (TypeError, ValueError):
        ri = None
    if ri == 1:
        headline = "New message from customer"
    elif ri == 0:
        headline = "New message from staff"
    else:
        headline = "New chat event"

    # senderName: set by Java ChatLogSenderDisplayService (CsClient / Customerservice / CustomerData)
    name_keys = (
        "senderName",
        "username",
        "userName",
        "realname",
        "realName",
        "name",
        "displayName",
        "nickname",
    )
    who: Optional[str] = None
    for k in name_keys:
        v = obj.get(k)
        if v is not None and str(v).strip():
            who = str(v).strip()
            break
    if not who:
        who = _short_sender_id(obj.get("customerId"), obj.get("uid"), obj.get("csid"))

    typ = str(obj.get("type") or "").lower()
    content = obj.get("content")
    cstr = str(content).strip() if content is not None else ""

    if "image" in typ:
        body = "[Image]"
    elif cstr:
        body = cstr
    else:
        body = "[No text]"

    return _truncate_telegram(f"{headline}\n\n{body}\n\nFrom: {who}")


def _format_telegram_text(payload: str) -> str:
    fmt = os.environ.get("TELEGRAM_MESSAGE_FORMAT", "human").strip().lower()
    if fmt in ("raw", "json"):
        s = payload.strip()
        return _truncate_telegram("New chat log line:\n\n" + s)

    try:
        obj: Any = json.loads(payload)
        if isinstance(obj, dict) and (
            "receive" in obj or "content" in obj or "customerId" in obj
        ):
            return _format_chat_json_human(obj)
    except json.JSONDecodeError:
        pass

    s = payload.strip()
    return _truncate_telegram("New chat log line:\n\n" + s)


def send_telegram(token: str, chat_id: str, text: str, api_base: str) -> None:
    url = f"{api_base.rstrip('/')}/bot{token}/sendMessage"
    r = requests.post(
        url,
        json={"chat_id": chat_id, "text": text},
        timeout=15,
    )
    if r.status_code != 200:
        raise RuntimeError(f"Telegram HTTP {r.status_code}: {r.text[:500]}")
    body = r.json()
    if not body.get("ok"):
        raise RuntimeError(f"Telegram API error: {body}")


class ChatLogHandler(FileSystemEventHandler):
    def __init__(
        self,
        log_dir: Path,
        state_path: Path,
        token: Optional[str],
        chat_id: Optional[str],
        api_base: str,
        receive_filter: Optional[Set[int]],
        when_no_receive: bool,
        include_non_json: bool,
    ) -> None:
        self.log_dir = log_dir
        self.state_path = state_path
        self.token = token
        self.chat_id = chat_id
        self.api_base = api_base
        self.receive_filter = receive_filter
        self.when_no_receive = when_no_receive
        self.include_non_json = include_non_json
        self._positions: Dict[str, int] = _load_state(state_path)
        self._lock = threading.Lock()

    def _real(self, path: str) -> str:
        try:
            return str(Path(path).resolve())
        except OSError:
            return path

    def _persist(self) -> None:
        _save_state(self.state_path, self._positions)

    def drain_file(self, file_path: str) -> None:
        key = self._real(file_path)
        if not key.endswith(".log"):
            return
        path = Path(file_path)
        if not path.is_file():
            return

        with self._lock:
            try:
                size = path.stat().st_size
            except OSError:
                return

            last = self._positions.get(key, 0)
            if last > size:
                last = 0
            if last == size:
                return

            try:
                with open(path, "rb") as f:
                    f.seek(last)
                    chunk = f.read()
            except OSError as e:
                print(f"[read] {path}: {e}", file=sys.stderr)
                return

            if not chunk:
                return

            ends_nl = chunk.endswith(b"\n")
            parts = chunk.split(b"\n")
            if not ends_nl:
                tail = parts[-1]
                complete_parts = parts[:-1]
            else:
                tail = b""
                complete_parts = parts

            new_pos = last + len(chunk) - len(tail)
            self._positions[key] = new_pos

        for raw in complete_parts:
            line = raw.rstrip(b"\r").decode("utf-8", errors="replace")
            if not line.strip():
                continue
            payload = _extract_payload(line)
            if payload is None:
                continue
            if not _should_notify(
                payload,
                self.receive_filter,
                self.when_no_receive,
                self.include_non_json,
            ):
                continue
            if not self.token or not self.chat_id:
                continue
            try:
                send_telegram(
                    self.token,
                    self.chat_id,
                    _format_telegram_text(payload),
                    self.api_base,
                )
                print(f"[telegram] sent ok ({path.name})")
            except Exception as e:
                print(f"[telegram] send failed: {e}", file=sys.stderr)

        with self._lock:
            self._persist()

    def on_modified(self, event) -> None:
        if event.is_directory:
            return
        self.drain_file(event.src_path)

    def on_created(self, event) -> None:
        if event.is_directory:
            return
        self.drain_file(event.src_path)

    def scan_existing(self) -> None:
        if not self.log_dir.is_dir():
            return
        for p in sorted(self.log_dir.glob("*.log")):
            self.drain_file(str(p))


def main() -> None:
    log_dir = Path(os.environ.get("CHAT_LOG_DIR", "logs/chat")).resolve()
    state_path = Path(os.environ.get("STATE_PATH", ".telegram_watcher_offsets.json")).resolve()
    token = os.environ.get("TELEGRAM_BOT_TOKEN", "").strip() or None
    chat_id = os.environ.get("TELEGRAM_CHAT_ID", "").strip() or None
    api_base = os.environ.get("TELEGRAM_API_URL", "https://api.telegram.org").strip()

    receive_filter = _parse_receive_filter()
    when_no_receive = _env_bool("NOTIFY_WHEN_NO_RECEIVE", False)
    include_non_json = _env_bool("INCLUDE_NON_JSON", False)

    if not token or not chat_id:
        print(
            "TELEGRAM_BOT_TOKEN / TELEGRAM_CHAT_ID not set — idle (mount logs and set env to enable).",
            file=sys.stderr,
        )
        while True:
            time.sleep(3600)

    if not log_dir.is_dir():
        print(f"CHAT_LOG_DIR is not a directory: {log_dir}", file=sys.stderr)
        sys.exit(1)

    handler = ChatLogHandler(
        log_dir,
        state_path,
        token,
        chat_id,
        api_base,
        receive_filter,
        when_no_receive,
        include_non_json,
    )
    handler.scan_existing()

    observer = Observer()
    observer.schedule(handler, str(log_dir), recursive=False)
    observer.start()

    try:
        poll_raw = os.environ.get("LOG_POLL_INTERVAL_SEC", "2").strip()
        poll_sec = float(poll_raw) if poll_raw else 2.0
    except ValueError:
        poll_sec = 2.0

    if poll_sec > 0:

        def _poll_loop() -> None:
            while True:
                time.sleep(poll_sec)
                try:
                    handler.scan_existing()
                except Exception as e:
                    print(f"[poll] scan failed: {e}", file=sys.stderr)

        threading.Thread(target=_poll_loop, daemon=True, name="log-poll").start()
        print(
            f"Watching {log_dir} (state {state_path}); poll every {poll_sec}s "
            f"(handles Docker bind mounts where file events are unreliable)",
            flush=True,
        )
    else:
        print(f"Watching {log_dir} (state {state_path}); poll disabled", flush=True)

    try:
        while True:
            time.sleep(1)
    except KeyboardInterrupt:
        observer.stop()
    observer.join()


if __name__ == "__main__":
    main()
