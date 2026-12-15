# AGENTS.md

本仓库（kalimdor-mono）的 Agent 入口与 [CLAUDE.md](CLAUDE.md) 相同。

- 设计事实源：[`kalimdor-design/README.md`](kalimdor-design/README.md)
- 规范：[`kalimdor-design/CONVENTIONS.md`](kalimdor-design/CONVENTIONS.md)
- 范例：`kalimdor-sample` 三端竖切
- 后端工具：[`kalimdor-design/current/framework-utils.md`](kalimdor-design/current/framework-utils.md)
- 完成标准：跑通 `scripts/verify`

## 国内环境：Docker 与镜像

本机已有 `docker`，且仓库根 `docker compose up -d` 能拉到镜像时，按原流程走。

没有 Docker 时，从 Docker 官网安装对应系统的 Docker Desktop，装完重开终端。安装需要管理员权限，可能要重启，不要静默安装。Windows 上初始化时，先提示用户安装 WSL2，优先用 WSL 3。在 PowerShell 执行 `wsl --status` 和 `wsl --version`。命令不存在、未安装、默认版本不是 2、`wsl --version` 跑不了，或版本低于 3.0 时，把离线包交给用户：[wsl.3.0.5.0.x64.msi](https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi)（367788032 字节），请用户安装后重开终端。不要静默安装。已经有能用的 WSL2、版本低于 3 时，同样给出这份离线包，提示换成 3.0.5.0；用户明确说沿用当前版本，再继续。然后再装 Docker Desktop，使用 WSL2 后端，不要改成 Hyper-V。Mac 不安装这份 WSL。

拉不到 Docker Hub 时，为 Docker 配置镜像加速器，再执行 `docker compose pull` 与 `docker compose up -d`。`docker-compose.yml` 使用 `mysql:8.0.44` 和 `redis:8.10.2`。MinIO 不在 compose 里，跑 MySQL / Redis 时不要启动它。

这一节与 [CLAUDE.md](CLAUDE.md) 同名一节是同一份说明。改这段时两处一起改。
