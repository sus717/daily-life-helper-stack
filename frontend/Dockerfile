# 多阶段构建：node 构建前端，再把 dist 拷进 nginx
# 适配 ARM64（Oracle 免费实例）

# ---- 构建阶段 ----
FROM node:18-alpine AS build
WORKDIR /build
COPY package*.json ./
RUN npm install
COPY . .
# 生产构建：读取 .env.production（VITE_USE_LOCAL=false，走真实 /api）
RUN npm run build

# ---- 运行阶段 ----
FROM nginx:alpine
COPY --from=build /build/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
