# Elephant-Chat

[简体中文](./README_zh.md) | English

🚀 Current Version: v0.0.1

**Elephant-Chat** is an open customer-chat platform: a full-stack reference implementation you can run locally or extend for production. It combines a **Spring Boot** backend, **Go** services (API gateway and Centrifuge-based realtime), a **Vue** live-chat frontend, **nginx** at the edge, and supporting infrastructure (**Redis**, **MySQL**, **Cassandra**, **RocketMQ**, **MinIO**), plus a small **GeoIP** service.

---

## Table of contents

- [Features](#features)
- [Architecture](#architecture)
- [Repository layout](#repository-layout)
- [Documentation](#documentation)
- [Quick start](#quick-start)
- [Requirements](#requirements)
- [Minimum requirements](#minimum-requirements)
- [Configuration highlights](#configuration-highlights)
- [Security & secrets](#security--secrets)
- [Contributing](#contributing)
- [License](#license)
- [中文文档](#chinese-readme)

---

## Features

- **Realtime messaging** via Go services and Centrifuge
- **Operator / CS workflows** backed by Spring Boot and persistent storage
- **Container-first workflow** with Docker Compose for reproducible environments (`dev`, `qa`, `prod`)
- **Hybrid development**: run Spring on the host while the rest of the stack stays in Docker
- **Optional Telegram log watcher** for alerts from Spring `chat.user_message` logs — see [RUN.md — Telegram chat alerts](RUN.md#optional--telegram-chat-alerts-telegram-log-watcher)

---

## Architecture

| Layer | Technology |
|--------|------------|
| Edge | nginx |
| Frontend | Vue (`livechat_frontend/`) |
| Core API | Spring Boot (`chat-java/`) |
| Gateway & realtime | Go (`chat-gateway/`, `chat-go/`) |
| Geo | Lightweight IP service (`ipservice/`) |
| Data & messaging | MySQL, Redis, Cassandra, RocketMQ, MinIO |

Compose definitions live under `docker/`; environment-specific values under `deploy/env/`.

---

## Repository layout

| Path | Role |
|------|------|
| `chat-java/` | Spring Boot application |
| `chat-gateway/` | Go gateway |
| `chat-go/` | Go realtime / Centrifuge-related services |
| `livechat_frontend/` | Vue UI |
| `docker/` | Compose files and service configs |
| `deploy/` | `up` / `run-spring-local` scripts and env templates |
| `ipservice/` | GeoIP helper (expects `GeoLite2-City.mmdb`; see RUN.md) |
| `telegram-log-watcher/` | Optional log tail → Telegram bot |

---

## Documentation

| Document | Purpose |
|----------|---------|
| [RUN.md](RUN.md) | End-to-end runbook: Docker, network, GeoIP, env files, ports, logs, optional Telegram |
| [deploy/README.md](deploy/README.md) | Deploy modes, VS Code / Cursor tasks, what `up` composes |

---

## Quick start

Always work from the **repository root** (the directory that contains `docker/` and `deploy/`), not only `chat-java/`.

1. Install **Docker** with **Compose v2**.
2. Create the shared network once: `docker network create docker_backend`
3. Copy or edit env templates in `deploy/env/` (`dev.env`, `qa.env`, `prod.env`) and add GeoIP data per RUN.md.
4. Start the stack (pick **one** mode; use the same env name, e.g. `dev`):

| Mode | Windows (PowerShell) | Linux / macOS |
|------|----------------------|---------------|
| **Full Docker** (Spring in a container) | `.\deploy\up.ps1 -Env dev` | `./deploy/up.sh dev` |
| **Local Spring** (IDE + Docker for dependencies) | `.\deploy\up.ps1 -Env dev -LocalSpring` then `.\deploy\run-spring-local.ps1 -StackEnv dev` | `./deploy/up.sh dev --local-spring` then `./deploy/run-spring-local.sh dev` |

Do **not** run the `spring-app` container and host Spring at the same time — they both use port **22599**.

**VS Code / Cursor:** open the repo root. Use **Terminal → Run Task…** or **Run and Debug** as described in [deploy/README.md](deploy/README.md).

---

## Requirements

- **Docker** with **Compose v2** (`docker compose`)
- One-time Docker network: `docker_backend`
- **GeoIP:** `ipservice/GeoLite2-City.mmdb` (see RUN.md)
- Env files under **`deploy/env/`**

<a id="minimum-requirements"></a>

### Minimum requirements

The stack runs **many** containers (MySQL, Cassandra, RocketMQ, MinIO, Redis, Spring or Go frontends, nginx, etc.). Plan host resources accordingly.

| Resource | Minimum | Recommended (comfortable local dev) |
|----------|---------|--------------------------------------|
| **RAM** | 8 GB total (host) | **16 GB** or more |
| **CPU** | 2 cores / threads | **4** or more |
| **Free disk** | ~20 GB | **30 GB+** (images, volumes, build cache) |

**Docker Desktop (Windows / macOS):** Give the Linux VM **enough memory** (often **8 GB+** reserved for Docker) so Cassandra, RocketMQ, and MySQL can stay up. If services **OOM** or exit during startup, increase Docker’s memory limit before tuning individual containers.

**Way 2 — local Spring:** You still need the resources above for the **Docker** side. On the host, use **JDK 11+** and the bundled **`chat-java/mvnw`**; you do **not** need a separate Go or Node install for the default Compose build path.

---

## Configuration highlights

- **`ROCKET_URL`** in each env file should be **`rmq-namesrv:9876`** for this Compose layout.
- Hybrid (local Spring) uses **`docker/rocketmq/broker.conf`** and host port **10911** so RocketMQ works from both containers and the host JVM.
- **nginx** uses domains from your env (`UI_DOMAIN`, `CHAT_DOMAIN`, `CHATCS_DOMAIN`, `API_DOMAIN`) — see deploy README.

---

## Security & secrets

`deploy/env/dev.env`, `qa.env`, and `prod.env` are **templates** suitable for version control. Put machine-specific secrets in **`deploy/env/<name>.local.env`** (gitignored; see `.gitignore`) and merge when you run Compose (e.g. two `--env-file` flags: template first, then `.local.env`). Details: [RUN.md](RUN.md) and [deploy/README.md](deploy/README.md).

---

## Contributing

Contributions are welcome: bug reports, documentation improvements, and pull requests.

1. **Open an issue** first for large changes or design questions so maintainers can align with you early.
2. **Fork** the repository and create a **feature branch** from the branch you target (this repo uses **`dev` → `qa` → `prod`** promotion).
3. Keep changes **focused**; match existing style and conventions.
4. **Test** your change with the stack mode you use (full Docker or local Spring) and mention that in the PR description.

If you add a formal **`CONTRIBUTING.md`** later, link it from this section.

---

## License

This repository is intended to be **open source**. If no `LICENSE` file is present yet, add one at the repository root (for example MIT, Apache-2.0, or another OSI-approved license) so downstream users know their rights and obligations.

---

<a id="chinese-readme"></a>

## 中文文档

**Elephant-Chat** 是一套面向客服与实时对话场景的**开源全栈参考实现**：以 **Spring Boot** 为主业务后端，**Go** 承担网关与基于 **Centrifuge** 的实时能力，**Vue** 作为前端，**nginx** 作为入口，并集成 **Redis**、**MySQL**、**Cassandra**、**RocketMQ**、**MinIO** 等基础设施，以及轻量 **GeoIP** 服务。

---

## 目录

- [功能概览](#功能概览)
- [架构说明](#架构说明)
- [代码目录](#代码目录)
- [文档索引](#文档索引)
- [快速开始](#快速开始)
- [环境要求](#环境要求)
- [最低配置](#minimum-requirements-zh)
- [配置要点](#配置要点)
- [安全与密钥](#安全与密钥)
- [参与贡献](#参与贡献)
- [开源许可](#开源许可)

---

## 功能概览

- 基于 Go 与 Centrifuge 的**实时消息**能力  
- Spring Boot 支撑的**客服 / 业务**流程与持久化  
- **Docker Compose** 一键拉起可复现环境（`dev` / `qa` / `prod`）  
- **混合开发**：Spring 在宿主机运行，其余依赖仍在容器中  
- **可选 Telegram 日志告警**：监听 Spring `chat.user_message` 日志 — 详见 [RUN.md — Telegram](RUN.md#optional--telegram-chat-alerts-telegram-log-watcher)

---

## 架构说明

| 层次 | 技术 |
|------|------|
| 入口 | nginx |
| 前端 | Vue（`livechat_frontend/`） |
| 核心业务 | Spring Boot（`chat-java/`） |
| 网关与实时 | Go（`chat-gateway/`、`chat-go/`） |
| 地理位置 | `ipservice/` |
| 数据与消息 | MySQL、Redis、Cassandra、RocketMQ、MinIO |

Compose 文件位于 `docker/`，各环境变量位于 `deploy/env/`。

---

## 代码目录

| 路径 | 说明 |
|------|------|
| `chat-java/` | Spring Boot 应用 |
| `chat-gateway/` | Go 网关 |
| `chat-go/` | Go 实时相关服务 |
| `livechat_frontend/` | Vue 前端 |
| `docker/` | Compose 与服务配置 |
| `deploy/` | 启动脚本与环境模板 |
| `ipservice/` | GeoIP（需 `GeoLite2-City.mmdb`，见 RUN.md） |
| `telegram-log-watcher/` | 可选：日志 tail → Telegram |

---

## 文档索引

| 文档 | 说明 |
|------|------|
| [RUN.md](RUN.md) | 完整运行指南：Docker、网络、GeoIP、环境变量、端口、日志、Telegram 等 |
| [deploy/README.md](deploy/README.md) | 部署模式、VS Code / Cursor 任务、`up` 所加载的 Compose |

---

## 快速开始

请在**仓库根目录**操作（包含 `docker/` 与 `deploy/` 的目录），不要只在 `chat-java/` 下执行。

1. 安装带 **Compose v2** 的 **Docker**。  
2. 一次性创建共享网络：`docker network create docker_backend`  
3. 按 RUN.md 准备 `deploy/env/` 下环境文件与 GeoIP 数据。  
4. 启动（二选一；环境名保持一致，例如 `dev`）：

| 模式 | Windows（PowerShell） | Linux / macOS |
|------|------------------------|---------------|
| **全 Docker**（Spring 在容器内） | `.\deploy\up.ps1 -Env dev` | `./deploy/up.sh dev` |
| **本机 Spring**（其余在 Docker） | `.\deploy\up.ps1 -Env dev -LocalSpring`，再执行 `.\deploy\run-spring-local.ps1 -StackEnv dev` | `./deploy/up.sh dev --local-spring`，再执行 `./deploy/run-spring-local.sh dev` |

**不要**同时运行 `spring-app` 容器与本机 Spring —— 二者会争用端口 **22599**。

**VS Code / Cursor：** 打开仓库根目录，任务与调试说明见 [deploy/README.md](deploy/README.md)。

---

## 环境要求

- **Docker** 与 **Compose v2**（`docker compose`）  
- 一次性创建网络：`docker_backend`  
- **GeoIP：** `ipservice/GeoLite2-City.mmdb`（见 RUN.md）  
- **`deploy/env/`** 下的环境文件  

<a id="minimum-requirements-zh"></a>

### 最低配置

本栈会同时运行**多个**容器（MySQL、Cassandra、RocketMQ、MinIO、Redis、Spring 或 Go 相关服务、nginx 等），宿主机请预留足够资源。

| 资源 | 最低建议 | 本地开发较舒适 |
|------|----------|----------------|
| **内存** | 宿主机总计 **8 GB** | **16 GB** 或以上 |
| **CPU** | **2** 核 / 线程 | **4** 核或以上 |
| **磁盘剩余** | 约 **20 GB** | **30 GB+**（镜像、数据卷、构建缓存） |

**Docker Desktop（Windows / macOS）：** 为 Linux 虚拟机分配**足够内存**（常见做法是 Docker 单独预留 **8 GB+**），以便 Cassandra、RocketMQ、MySQL 等能稳定启动。若容器 **OOM** 或启动即退出，请先提高 Docker 内存上限，再考虑调单个服务资源。

**本机 Spring（Way 2）：** 除上述 **Docker** 资源外，宿主机需 **JDK 11+**，并使用仓库自带的 **`chat-java/mvnw`**；在默认由 Compose 构建镜像的路径下，**不必**单独安装 Go 或 Node。

---

## 配置要点

- 各环境文件中 **`ROCKET_URL`** 在本仓库 Compose 布局下应为 **`rmq-namesrv:9876`**。  
- 混合模式依赖 **`docker/rocketmq/broker.conf`** 与宿主机端口 **10911**，以便容器与宿主机 JVM 均能访问 RocketMQ。  
- **nginx** 使用环境变量中的域名（`UI_DOMAIN`、`CHAT_DOMAIN`、`CHATCS_DOMAIN`、`API_DOMAIN`）— 详见 deploy 文档。

---

## 安全与密钥

`deploy/env/` 下的 `dev.env`、`qa.env`、`prod.env` 可作为**可入库的模板**。机器独享的密钥请放在 **`deploy/env/<name>.local.env`**（已由 `.gitignore` 忽略），启动 Compose 时与模板合并（例如两个 `--env-file`：先模板后 `.local.env`）。更多说明见 [RUN.md](RUN.md) 与 [deploy/README.md](deploy/README.md)。

---

## 参与贡献

欢迎通过 Issue 与 Pull Request 参与：缺陷报告、文档改进、功能补丁均可。

1. 较大改动或设计问题建议**先开 Issue** 与维护者对齐。  
2. **Fork** 仓库后，从目标分支（通常为 **`dev`**）创建功能分支。  
3. 改动尽量**聚焦**，并遵循现有代码风格。  
4. 在 PR 中说明你在**全 Docker**或**本机 Spring**模式下的验证情况。

若后续增加正式的 **`CONTRIBUTING.md`**，可在此处加入链接。

---

## 开源许可

本仓库定位为**开源项目**。若根目录尚未包含 **`LICENSE`** 文件，建议在仓库根目录补充 OSI 认可的许可证文本（例如 MIT、Apache-2.0 等），以便使用者明确权利与义务。
