# How to run this project

This guide walks you through running the full stack on **Windows**, **Linux**, or **macOS**. You do **not** need deep Docker experience—follow the steps in order.

---

## What you are starting

The project runs several services together: databases (Redis, MySQL, Cassandra), message queue (RocketMQ), object storage (MinIO), a Spring app, Go services (gateway + realtime chat), a Vue frontend, nginx at the edge, a small geo-IP service, and an optional **Telegram log watcher** that reads Spring chat logs for CS notifications.

**Configuration** for each environment lives in plain text files under `deploy/env/`:

| Environment | File |
|-------------|------|
| Development | `deploy/env/dev.env` |
| QA | `deploy/env/qa.env` |
| Production | `deploy/env/prod.env` |

**Git workflow** (recommended): work on `dev`, then promote with pull requests **dev → qa → prod**. The **same code** goes to each stage; only the env file (and secrets on the server) change.

---

## Step 1 — Install Docker

1. Install **Docker Desktop** (Windows or Mac) or **Docker Engine** (Linux).
2. Start Docker and wait until it reports **running**.
3. Confirm Compose works. Open a terminal and run:

   ```bash
   docker compose version
   ```

   If that fails, try:

   ```bash
   docker --version
   ```

   You need **Docker Compose v2** (`docker compose`, not only the old `docker-compose`).

---

## Step 2 — Open the project folder

1. Clone or copy the repository to your machine.
2. In your terminal, go to the **root** of the repo (the folder that contains `docker/` and `deploy/`).

   **Windows (PowerShell):**

   ```powershell
   cd E:\path\to\Elephant-Chat
   ```

   **Linux / macOS:**

   ```bash
   cd ~/path/to/Elephant-Chat
   ```

   Stay in this folder for the remaining steps.

   **VS Code / Cursor:** use **File → Open Folder** on this same **repo root**. Commands like `.\deploy\up.ps1` and workspace **Tasks** assume the cwd is here, not inside `chat-java/`.

---

## Step 3 — Create the Docker network (one time)

All services share a Docker network named `docker_backend`. Create it once:

```bash
docker network create docker_backend
```

- If you see a message that the network **already exists**, you can ignore it.
- If you see **permission denied** on Linux, run the same command with `sudo`, or add your user to the `docker` group.

---

## Step 4 — Prepare data folders (optional but helpful)

The stack stores some data under `docker/persist/`. Creating folders early avoids first-run surprises.

**Linux / macOS** — from the `docker` folder:

```bash
cd docker
chmod +x setup_persist.sh
./setup_persist.sh
cd ..
```

**Windows (PowerShell)** — from the repo root, you can create the main folders manually if they do not exist:

```powershell
New-Item -ItemType Directory -Force -Path docker/persist/mysql/data, docker/persist/cassandra/data, docker/persist/minio/data, docker/persist/rocketmq/store, docker/persist/rocketmq/logs, docker/persist/nginx/cache | Out-Null
```

---

## Step 5 — GeoIP file for `ipservice`

The **ipservice** container expects this file on your computer:

`ipservice/GeoLite2-City.mmdb`

1. Obtain **MaxMind GeoLite2 City** (free tier with account; follow MaxMind’s current instructions).
2. Save the database as **`GeoLite2-City.mmdb`**.
3. Place it in the **`ipservice/`** folder next to that service’s `Dockerfile`. That path is listed in **`.gitignore`** so the database file is not committed.

If this file is missing, the ipservice container may fail when you start the full stack.

---

## Step 6 — Check your environment file

1. Open the file that matches how you will run—for first tries, use **`deploy/env/dev.env`**.
2. Quick checks:
   - **`UI_DOMAIN`**, **`CHAT_DOMAIN`**, **`CHATCS_DOMAIN`**, **`API_DOMAIN`** should match the hostnames you use in the browser (or your test hosts file).
   - Use **full URLs** in variables (for example `https://…`). Avoid putting one env variable inside another in the same file—Docker Compose does not expand nested references reliably in `.env` files.
   - **`CHAT_DECRYPT_KEY_HEX`** must be **64** hex characters; **`CHAT_DECRYPT_IV_HEX`** must be **32** hex characters. The Go chat service will not start if these are wrong or empty.
   - **`ROCKET_URL`** should stay **`rmq-namesrv:9876`** for every env file (**dev / qa / prod**) when you run this project’s Docker Compose stack. It is the in-network name server hostname, not a fixed `172.18.x.x` address.

Treat these files as **secrets** if they contain passwords. Do not share them publicly.

- **Gitignored overrides:** **`deploy/env/<name>.local.env`** holds machine-only values (tokens, etc.); it is **not** committed (see **`.gitignore`**). Merge into **`dev.env`** or pass a second **`--env-file`** to **`docker compose`** (see **Optional — Telegram** → Security and git).
- **Telegram (optional):** The stack can run **`telegram-log-watcher`** (see **Optional — Telegram chat alerts** after Step 8). You need **`TELEGRAM_BOT_TOKEN`** and **`TELEGRAM_CHAT_ID`** in the env Compose uses if you want alerts; otherwise leave them empty.

---

## Step 7 — Start the stack

You must run commands from the **repository root** (where `docker/` and `deploy/` are visible).

Pick **exactly one** workflow. Use the **same** env name for `up` and for `run-spring-local` (e.g. both **`dev`**, both **`qa`**, or both **`prod`**). Compose files are identical; only `deploy/env/<name>.env` changes. RocketMQ (`docker/rocketmq/broker.conf`, port **10911**) is set up so **both** ways work for **every** env file.

| | **Way 1 — 100% Docker** (Spring in a container) | **Way 2 — Local Spring** (IDE / VS Code / `mvnw` on host) |
|--|------------------|----------------------------------------|
| **Use when** | One command; you do not need host JVM debugging | Breakpoints, fast reload, or VS Code Java debug |
| **Windows** | `.\deploy\up.ps1 -Env dev` (or `qa` / `prod`) | `.\deploy\up.ps1 -Env dev -LocalSpring`, then `.\deploy\run-spring-local.ps1 -StackEnv dev` (same pattern for `qa` / `prod`) |
| **Linux / macOS** | `./deploy/up.sh dev` (or `qa` / `prod`) | `./deploy/up.sh <name> --local-spring`, then `./deploy/run-spring-local.sh <name>` |
| **`docker compose`** | Include `-f docker/compose_spring.yml` | Omit `compose_spring.yml` |

**VS Code / Cursor:** Repository root must be the project folder. Tasks cover **full stack** and **LocalSpring** for **dev, qa, prod**. **Run and Debug** lists three Java launches (**dev / qa / prod**); each refreshes `deploy/env/.vscode-spring-launch.<name>.env` before starting. **Way 1 (100% Docker)** does **not** use those launches—Spring runs **inside** `spring-app`; use container logs or attach‑to‑JVM tooling if you need that. **Way 2** matches **`run-spring-local`** (DB, Redis, Cassandra, RocketMQ on `127.0.0.1`, `CENTRIFUGE_*` / `APP_API_BASE` forced to localhost so the stack matches local Docker even when `qa.env` / `prod.env` list public URLs).

**Do not** run the Spring container **and** `run-spring-local` at the same time—both bind port **22599**. To switch modes: `docker compose … down` (same `-f` list you used for `up`), then start the other workflow.

**Verify which mode you are in:** `docker ps` — if you see **`spring-app`**, you are on Way 1; if not, start Spring via the script/IDE (Way 2).

### Option A — Windows (simplest)

PowerShell:

```powershell
.\deploy\up.ps1 -Env dev
```

For QA or production:

```powershell
.\deploy\up.ps1 -Env qa
.\deploy\up.ps1 -Env prod
```

The script passes `deploy/env/<name>.env` to Docker Compose and starts all services.

### Option B — Linux / macOS (or any OS without PowerShell)

Use the same Compose files and env file. From the repo root:

```bash
docker compose \
  --env-file deploy/env/dev.env \
  -f docker/compose_infra.yml \
  -f docker/compose_gateway.yml \
  -f docker/compose_go.yml \
  -f docker/compose_ipservice.yml \
  -f docker/compose_spring.yml \
  -f docker/compose_frontend.yml \
  -f docker/compose_nginx.yml \
  -f docker/compose_telegram_watcher.yml \
  up -d --build
```

Replace `deploy/env/dev.env` with `deploy/env/qa.env` or `deploy/env/prod.env` when you target another environment.

**Telegram log watcher:** The extra **`-f docker/compose_telegram_watcher.yml`** line matches **`deploy/up.ps1`** and **`deploy/up.sh`**. Full setup (token vs chat id, `getUpdates`, security) is in **Optional — Telegram chat alerts** after Step 8. [deploy/README.md](deploy/README.md) lists the same Compose files.

### Option C — Windows without the script

PowerShell uses **backtick** (`) for line continuation:

```powershell
docker compose `
  --env-file deploy/env/dev.env `
  -f docker/compose_infra.yml `
  -f docker/compose_gateway.yml `
  -f docker/compose_go.yml `
  -f docker/compose_ipservice.yml `
  -f docker/compose_spring.yml `
  -f docker/compose_frontend.yml `
  -f docker/compose_nginx.yml `
  -f docker/compose_telegram_watcher.yml `
  up -d --build
```

### Option D — Docker without Spring (run Spring in VS Code / local JVM)

Use the **same** **`<name>`** (`dev`, `qa`, or `prod`) for `up.ps1 -Env` and `run-spring-local.ps1 -StackEnv`. Examples below use **`dev`**.

1. Start everything **except** the Spring container (frees port **22599** on the host).

   **Windows (PowerShell):**

   ```powershell
   .\deploy\up.ps1 -Env dev -LocalSpring
   ```

   (`-WithoutSpring` means the same thing as `-LocalSpring`.)

   **Linux / macOS:**

   ```bash
   chmod +x deploy/up.sh deploy/run-spring-local.sh   # first time only
   ./deploy/up.sh dev --local-spring
   ```

   Equivalent `docker compose` list: same as Option B, but **omit** `-f docker/compose_spring.yml` (keep **`compose_telegram_watcher.yml`** if you want the same file list as `up.sh --local-spring`).

2. Wait until infra and `cassandra-init` have finished (same as full stack).

3. Start Spring on the host (loads **`deploy/env/<name>.env`** for secrets; connects to **127.0.0.1** and published ports):

   **Windows:**

   ```powershell
   .\deploy\run-spring-local.ps1 -StackEnv dev
   ```

   **Linux / macOS:**

   ```bash
   ./deploy/run-spring-local.sh dev
   ```

   (`-StackEnv` matches the env file name, same as `-Env` on `up.ps1`.)

4. Optional tweaks: **`deploy/env/local-spring-host.env`** (no secrets) is applied last by both scripts.

**Hybrid mode (RocketMQ):** The broker advertises **`host.docker.internal:10911`** via `docker/rocketmq/broker.conf`, and **`10911`** is published on the host (`compose_infra` `rmq-broker`). That lets **Spring on the host** reach the same broker address that **chat-gateway** (in Docker) gets from the name server. Gateway/Go/Spring containers include `extra_hosts: host.docker.internal:host-gateway` so Linux resolves that name too. If you changed broker metadata against old volume data, reset RocketMQ store only when you know it is safe: `docker compose ... stop rmq-broker` and clear `docker/persist/rocketmq/store`, then bring the stack up again.

---

## Step 8 — Confirm that containers are running

```bash
docker ps
```

For **full Docker**, you should see **`spring-app`** among redis, mysql, nginx, and others. If you used **`-WithoutSpring` / `--without-spring`**, you should **not** see `spring-app`—Spring should be running in your IDE instead. If a container **exits immediately**, inspect its logs (see Step 10). You should also see **`telegram-log-watcher`** (it **idles** until both Telegram variables are set).

---

## Optional — Telegram chat alerts (`telegram-log-watcher`)

`deploy/up.ps1` and `deploy/up.sh` start **`telegram-log-watcher`**, which reads **new lines** in **`chat-java/logs/chat`** (Spring logger **`chat.user_message`**, see `chat-java` `log4j2.xml`) and calls the [Telegram Bot API](https://core.telegram.org/bots/api) to notify customer service. **No Go/Java code changes** are required for this path.

### The two env variables

| Variable | Meaning |
|----------|---------|
| **`TELEGRAM_BOT_TOKEN`** | Secret string from **@BotFather** when you create the bot (`digits:letters…`). This is **who** is sending (the bot). |
| **`TELEGRAM_CHAT_ID`** | **Numeric** id of the chat that receives messages (**where** to send). It is **not** a URL. Typical private chat: positive integer (e.g. `6445877106`). Groups often use a **negative** id (e.g. `-100…`). |

Set both in **`deploy/env/dev.env`** (or **`qa.env` / `prod.env`**) to enable sending. If either is **empty**, the container keeps running but **does nothing** (no API calls).

### How to obtain `TELEGRAM_CHAT_ID`

1. In Telegram, open **your** bot (e.g. `t.me/YourBot`) and send **`/start`** or **`hi`**. The bot often **does not reply**; that is normal unless you add separate bot code.
2. In a browser, open **one** URL (no space inside the token):

   `https://api.telegram.org/bot` + **YOUR_TOKEN** + `/getUpdates`

3. In the JSON response, find **`"chat":{"id": … }`**. Copy **only that number** into **`TELEGRAM_CHAT_ID=`** in your env file.

**If you see `"ok":true` but `"result":[]`:** send another message to the bot, then refresh the page. If it stays empty, clear a conflicting webhook (once, with your token):

`https://api.telegram.org/bot` + **YOUR_TOKEN** + `/deleteWebhook?drop_pending_updates=true`

Then message the bot again and retry **`getUpdates`**. Details: [getUpdates](https://core.telegram.org/bots/api#getupdates).

### Security and git

- Anyone with the **token** can control your bot. **Do not** paste it in chat, email, or screenshots. If it leaks, use **@BotFather** → **/mybots** → your bot → **Revoke** token and put the **new** token in your env file only.
- **`deploy/env/dev.env`**, **`qa.env`**, and **`prod.env`** are tracked as shared templates. For secrets, use a **gitignored** **`deploy/env/<name>.local.env`** (see **`.gitignore`**): either paste overrides there and **merge** into the file you use day to day, or invoke **`docker compose`** with **`--env-file deploy/env/dev.env --env-file deploy/env/dev.local.env`** (same **`-f`** list as **Step 7**). **`deploy/up.ps1`** currently passes **one** env file unless you extend the script.

### Filtering and logs

- **`NOTIFY_RECEIVE_VALUES`**: only lines whose JSON **`"receive"`** matches are sent. Values depend on your client/proto — open **`chat-java/logs/chat/chat-message.log`** and compare customer vs staff lines. Examples: **`1`** = customer only (common in current logs), **`0`** = staff only, **`0,1`** = both, **`all`** = any. Compose default is **`0`** if unset; override in **`deploy/env/<env>.env`**.
- Watcher logs: **`docker logs telegram-log-watcher`**.
- **Docker Desktop (Windows) + bind-mounted `chat-java/logs`:** Linux file-watch events are often **not** delivered for changes made on the host, so alerts may look “delayed” or missing. The watcher **polls** the log directory every **`LOG_POLL_INTERVAL_SEC`** seconds (default **2**, set in **`compose_telegram_watcher.yml`**). Set **`LOG_POLL_INTERVAL_SEC=0`** on pure Linux if you want inotify only.
- **Message shape:** Default **`TELEGRAM_MESSAGE_FORMAT=human`** sends **`New message from customer`** or **`New message from staff`** (from JSON **`receive`**), then message text (or **`[Image]`** / **`[No text]`**), then **`From:`**. Spring adds **`senderName`** only when a row exists (**`chat_cs_client`**, **`customer_data`**, or staff **`chat_customerservice`**); **guests** with no matching row get **`From:`** from a **short id** only (same as before). Use **`raw`** for the full JSON line (debug).

### After you change the env file

Run the same **`up`** command as in **Step 7** again (or **`docker compose … up -d`** with the **same** `--env-file` and **`-f`** list) so **`telegram-log-watcher`** receives the new values.

**Way 2 (Local Spring):** Logs still land under **`chat-java/logs/`** on the host, which is the same folder mounted into **`telegram-log-watcher`**, so alerts work as long as Spring is writing the chat log there.

---

## Step 9 — Open the app in a browser

Typical entry points:

- **Port 80** — edge nginx (depends on your `UI_DOMAIN` and local DNS or hosts file).
- **Port 9090** — frontend container directly (useful for quick checks).

Exact URLs depend on values in your `deploy/env/*.env` file and whether you use **HTTP** or **HTTPS**. If the browser page is **HTTPS**, websocket URLs in the env file should normally use **`wss://`**, not `ws://`, to avoid mixed-content errors.

---

## Step 10 — View logs (when something fails)

Use the **same** `--env-file` and `-f` list you used for `up`. Replace `dev.env` with `qa.env` or `prod.env` when that is what you started.

**Way 1** (full stack — includes `spring-app`):

```bash
docker compose \
  --env-file deploy/env/dev.env \
  -f docker/compose_infra.yml \
  -f docker/compose_gateway.yml \
  -f docker/compose_go.yml \
  -f docker/compose_ipservice.yml \
  -f docker/compose_spring.yml \
  -f docker/compose_frontend.yml \
  -f docker/compose_nginx.yml \
  -f docker/compose_telegram_watcher.yml \
  logs -f --tail=100
```

**Way 2** (`-LocalSpring` — **omit** `compose_spring.yml`):

```bash
docker compose \
  --env-file deploy/env/dev.env \
  -f docker/compose_infra.yml \
  -f docker/compose_gateway.yml \
  -f docker/compose_go.yml \
  -f docker/compose_ipservice.yml \
  -f docker/compose_frontend.yml \
  -f docker/compose_nginx.yml \
  -f docker/compose_telegram_watcher.yml \
  logs -f --tail=100
```

**Windows (PowerShell):** same `-f` lines as above for your mode, with backticks as in Step 7 Option C, ending with `logs -f --tail=100`.

---

## Step 11 — Stop the stack

Same compose command as `up`, but replace `up -d --build` with **`down`**, and use the **same** `-f` list (Way 1 includes `compose_spring.yml`; Way 2 does not; **both** include **`compose_telegram_watcher.yml`** if you use the same list as **`up.ps1`** / **`up.sh`**).

**Way 1 — `down`:**

```bash
docker compose \
  --env-file deploy/env/dev.env \
  -f docker/compose_infra.yml \
  -f docker/compose_gateway.yml \
  -f docker/compose_go.yml \
  -f docker/compose_ipservice.yml \
  -f docker/compose_spring.yml \
  -f docker/compose_frontend.yml \
  -f docker/compose_nginx.yml \
  -f docker/compose_telegram_watcher.yml \
  down
```

**Way 2 — `down`:**

```bash
docker compose \
  --env-file deploy/env/dev.env \
  -f docker/compose_infra.yml \
  -f docker/compose_gateway.yml \
  -f docker/compose_go.yml \
  -f docker/compose_ipservice.yml \
  -f docker/compose_frontend.yml \
  -f docker/compose_nginx.yml \
  -f docker/compose_telegram_watcher.yml \
  down
```

---

## Optional — Validate configuration without starting

This checks that YAML and variables combine correctly (no `up`). Pick the **`-f` list** that matches how you run (Way 1 includes `compose_spring.yml`; Way 2 omits it; include **`compose_telegram_watcher.yml`** to match **`up.ps1`** / **`up.sh`**).

**Way 1:**

```bash
docker compose \
  --env-file deploy/env/dev.env \
  -f docker/compose_infra.yml \
  -f docker/compose_gateway.yml \
  -f docker/compose_go.yml \
  -f docker/compose_ipservice.yml \
  -f docker/compose_spring.yml \
  -f docker/compose_frontend.yml \
  -f docker/compose_nginx.yml \
  -f docker/compose_telegram_watcher.yml \
  config
```

**Way 2:**

```bash
docker compose \
  --env-file deploy/env/dev.env \
  -f docker/compose_infra.yml \
  -f docker/compose_gateway.yml \
  -f docker/compose_go.yml \
  -f docker/compose_ipservice.yml \
  -f docker/compose_frontend.yml \
  -f docker/compose_nginx.yml \
  -f docker/compose_telegram_watcher.yml \
  config
```

---

## Ports you may see on the host

| Port(s) | Role |
|---------|------|
| 80, 443 | Nginx (edge) |
| 9090 | Livechat UI (direct to container) |
| 8866 | Chat gateway |
| 8865 | Chat Go (Centrifuge) |
| 22599 | Spring app (may be bound to localhost only—see compose) |
| 4545 | GeoIP `ipservice` (published as `127.0.0.1:4545` for host Spring) |
| 10911 | RocketMQ broker VIP (published for hybrid / `host.docker.internal` advertise) |
| 6379, 3306, 9042, 9876, 9000, 9001 | Redis, MySQL, Cassandra, RocketMQ name server, MinIO API/console |

For production, you will usually **not** expose database ports publicly—tighten that in your deployment.

---

## Common problems (short list)

| Symptom | What to try |
|---------|-------------|
| `.\deploy\up.ps1` not recognized | Your shell is not in the **repo root**; `cd` to the folder that contains `deploy/` (see Step 2). |
| Network `docker_backend` not found | Run Step 3 again. |
| Missing env file | Ensure `deploy/env/dev.env` (or qa/prod) exists and `-Env` matches the filename. |
| ipservice keeps restarting | Add `GeoLite2-City.mmdb` under `ipservice/`. |
| Websocket / “mixed content” errors | Use `wss://` in env when the site is served over HTTPS. |
| RocketMQ errors / messages not reaching Spring (hybrid) | See **Step 7** — **Hybrid mode (RocketMQ)**; check `docker/rocketmq/broker.conf` and published **10911**; recreate **`rmq-broker`** after broker config changes. |
| RocketMQ errors inside Docker (general) | Keep `ROCKET_URL=rmq-namesrv:9876` in all env files for this Compose layout. |
| Telegram watcher idles or never alerts | Set **`TELEGRAM_BOT_TOKEN`** and **`TELEGRAM_CHAT_ID`** (numeric id, not a URL); see **Optional — Telegram chat alerts**. Check **`docker logs telegram-log-watcher`**. |
| Telegram delayed / no alert when log updates (Windows host) | Rebuild **`telegram-log-watcher`** after pulling changes; default **poll every 2s** should pick up new lines. Ensure Spring writes to **`chat-java/logs/chat`**, not a different path. |

---

## Where to read more

- **[README.md](README.md)** (repo root) — short overview and links.
- **[deploy/README.md](deploy/README.md)** — deploy scripts, Compose list, VS Code tasks.

If you follow **Step 1 → Step 8** on any supported OS, you should have a running stack. Use **Step 10** whenever a service does not stay up.
