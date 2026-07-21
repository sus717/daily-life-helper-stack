# 日常便民生活管家（全栈部署版）

Spring Boot 3.2 + MySQL 8 后端，Vue3 + Vite 前端，使用 Docker Compose 一键部署。
数据存在服务器 MySQL，所有用户共享同一后端（账号隔离）。

## 目录结构

```
backend/              后端（Spring Boot 3.2 / Java 17 / MyBatis）
frontend/             前端（Vue3 / Vite / Element Plus / ECharts）
sql/init.sql          数据库初始化（建库 + 表结构 + 种子数据）
docker-compose.yml    编排 db / backend / web 三个服务
.env.example          环境变量示例（DB_ROOT_PASSWORD）
```

## 快速部署（以 Oracle Cloud 免费实例为例）

### 1. 准备 Oracle 实例
- 注册 Oracle Cloud Free Tier（需双币信用卡验证），创建一台 **Ampere A1 (ARM)** 实例（如 2 OCPU / 12GB，永久免费额度内）。
- 在 OCI 控制台「虚拟云网络 → 安全列表」放通入站规则：**TCP 8088、22**（web 已映射到宿主机 8088，放通后外部才能访问）。
- 实例系统选 Ubuntu 22.04 或 Oracle Linux。

### 2. 实例内安装 Docker
```bash
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER   # 执行后退出重登录生效
# 安装 compose 插件（新版 Docker 自带，缺则：）
sudo apt update && sudo apt install -y docker-compose-plugin
```

### 3. 拉代码并启动
```bash
git clone https://github.com/sus717/daily-life-helper-stack.git
cd daily-life-helper-stack

# 可选：修改数据库密码
cp .env.example .env
nano .env   # 把 DB_ROOT_PASSWORD 改成你自己的强密码

# 一键构建并启动（首次会联网拉镜像 + 构建，约几分钟）
docker compose up -d --build
```

### 4. 访问
浏览器打开 `http://<实例公网IP>:8088` 即可（web 映射到宿主机 8088 端口）。
默认账号：`admin` / `123456`（或 `user` / `123456`）。

> 本地 Docker Desktop 部署时，访问地址为 `http://localhost:8088`（无需放通云端口）。
> 若本机 8088 也被占用，改 `docker-compose.yml` 里 web 的 `"8088:80"` 为其他空闲端口即可。

## 工作原理
- `db`：MySQL 8 容器，首次启动自动建库并执行 `sql/init.sql`（含种子用户）。
- `backend`：Spring Boot 容器，监听 8082，连 `db` 服务。
- `web`：Nginx 容器，宿主机映射 8088、容器内监听 80，托管前端静态文件，并把 `/api/*` 反代到 `backend:8082`。

## 常用运维
```bash
docker compose ps                 # 查看服务状态
docker compose logs -f backend    # 看后端日志
docker compose down               # 停止并移除容器（数据卷保留）
docker compose up -d --build      # 代码更新后重新构建部署
```

## 数据备份
```bash
docker exec dlh-db mysqldump -uroot -p$DB_ROOT_PASSWORD daily_life_helper > backup.sql
```
