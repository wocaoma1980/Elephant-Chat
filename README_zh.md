# Elephant-Chat

简体中文 | [English](./README.md)

🚀 当前版本: v0.0.1

**Elephant-Chat** 是一套面向客服与实时对话场景的**开源全栈参考实现**：以 **Spring Boot** 为主业务后端，**Go** 承担网关与基于 **Centrifuge** 的实时能力，**Vue** 作为前端，**nginx** 作为入口，并集成 **Redis**、**MySQL**、**Cassandra**、**RocketMQ**、**MinIO** 等基础设施，以及轻量 **GeoIP** 服务。

---

## 目录

- [功能概览](#功能概览)
- [架构说明](#架构说明)
- [代码目录](#代码目录)
- [文档索引](#文档索引)
- [快速开始](#快速开始)
- [环境要求](#环境要求)
- [最低配置](#最低配置)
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
