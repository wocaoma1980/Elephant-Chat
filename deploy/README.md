# Deploy (any environment)

This repo promotes code by Git branches (`dev` → `qa` → `prod`), while environment-specific values are supplied at deploy time. You can add more env files (for example `staging`) and run `.\deploy\up.ps1 -Env <name>` once `deploy/env/<name>.env` exists.

**End-to-end run guide:** [RUN.md](../RUN.md) in the repo root.

## Modes (dev / qa / prod)

| Mode | What to run (always from **repo root**) |
|------|----------------------------------------|
| **Full Docker** | `.\deploy\up.ps1 -Env dev` — or `qa` / `prod` |
| **IDE Spring** (Docker = all except Spring) | `.\deploy\up.ps1 -Env <name> -LocalSpring` then `.\deploy\run-spring-local.ps1 -StackEnv <name>` |

Linux / macOS: `./deploy/up.sh <name>` and `./deploy/up.sh <name> --local-spring`, then `./deploy/run-spring-local.sh <name>`.  
**`-LocalSpring`** is the same as **`-WithoutSpring`**.

**Rules**

- Use the **same** `<name>` for `up` and `run-spring-local`.
- Never run **`spring-app`** and **`run-spring-local`** (or VS Code Java launch) together — port **22599**.
- **`ROCKET_URL=rmq-namesrv:9876`** in **dev / qa / prod** `.env` when using this repo’s Compose files.

## VS Code / Cursor

Open the **repository root** (not only `chat-java/`). Optional extensions: see [.vscode/extensions.json](../.vscode/extensions.json).

| Task / launch | Purpose |
|----------------|--------|
| **Docker: up (_env_, full stack)** | Way 1 — includes `spring-app` |
| **Docker: up (_env_, LocalSpring)** | Way 2 — frees host port 22599 |
| **Spring: run-local (_env_)** | Way 2 — `mvnw spring-boot:run` with correct env |
| **deploy: export VS Code Spring env (_env_)** | Writes `deploy/env/.vscode-spring-launch.<env>.env` (gitignored) |
| **Run and Debug** → **Spring Boot (debug) — _env_ + Docker deps** | Way 2 only; runs export task first, then `DemoApplication` |

For command-line help: `Get-Help .\deploy\up.ps1 -Full` (PowerShell).

## Run (quick reference)

```powershell
cd E:\path\to\Elephant-Chat   # repo root

notepad .\deploy\env\dev.env

# Way 1 — full stack
.\deploy\up.ps1 -Env dev
.\deploy\up.ps1 -Env qa
.\deploy\up.ps1 -Env prod

# Way 2 — Spring on host
.\deploy\up.ps1 -Env dev -LocalSpring
.\deploy\run-spring-local.ps1 -StackEnv dev

# Refresh VS Code debug env only (optional; preLaunch task does this too)
.\deploy\run-spring-local.ps1 -StackEnv dev -ExportLaunchEnv
```

## What `up.ps1` starts

`deploy/up.ps1` runs Docker Compose with:

- `docker/compose_infra.yml`
- `docker/compose_gateway.yml`
- `docker/compose_go.yml`
- `docker/compose_ipservice.yml`
- `docker/compose_spring.yml` (skipped with **`-LocalSpring`** / **`-WithoutSpring`**)
- `docker/compose_frontend.yml`
- `docker/compose_nginx.yml`
- `docker/compose_telegram_watcher.yml` (optional Telegram alerts from `chat-java/logs/chat`; set **`TELEGRAM_BOT_TOKEN`** and **`TELEGRAM_CHAT_ID`** in the env file, or leave unset and the watcher idles)

Variables come from `deploy/env/<env>.env` via **`docker compose --env-file`**.

**Local secrets (gitignored):** `deploy/env/*.local.env` — copy from a template or keep tokens only there; merge into your tracked env by hand, or run **`docker compose`** with a second **`--env-file`** (e.g. `dev.env` then `dev.local.env`). See **RUN.md** and root **`.gitignore`**.

`deploy/run-spring-local.ps1` loads that same env file for secrets, maps services to **`127.0.0.1`** and published ports (MySQL, Redis, Cassandra, RocketMQ name server, MinIO, geo service), optionally merges **`deploy/env/local-spring-host.env`**, then runs **`mvnw spring-boot:run`** in **`chat-java/`**.

**RocketMQ (hybrid + full Docker):** `docker/rocketmq/broker.conf` sets `brokerIP1 = host.docker.internal`; **`rmq-broker`** publishes **10911**. Recreate **`rmq-broker`** after changing broker config.

## Add a new environment

1. Create **`deploy/env/<name>.env`** (copy from `dev.env` and edit).
2. Run **`.\deploy\up.ps1 -Env <name>`** (and add matching VS Code tasks/launches if you use them).

## Notes

- Use **fully expanded URLs** in `deploy/env/*.env`. Docker Compose does **not** reliably expand nested `${OTHER_KEY}` inside `.env` values.
- **nginx** renders `docker/nginx/templates/*.template` with `envsubst` using **`UI_DOMAIN`**, **`CHAT_DOMAIN`**, **`CHATCS_DOMAIN`**, and **`API_DOMAIN`** from your env file.
