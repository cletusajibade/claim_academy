# =====================================================================
# Task Manager web image (Week 13 Day 1). Build:  docker build -t task-manager-web ./web
# Stage 1: Node builds the React app into static files (dist/).
# Stage 2: nginx serves those files AND forwards /api/... to the API container.
# =====================================================================

# ---------- Stage 1: build ----------
FROM node:24-alpine AS build
WORKDIR /build
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
# Vite bakes VITE_* variables into the JavaScript AT BUILD TIME.
# "/api" = same address as the page: nginx forwards it to the API, so no CORS and no hard-coded host.
ARG VITE_API_URL=/api
ENV VITE_API_URL=$VITE_API_URL
RUN npm run build

# ---------- Stage 2: serve ----------
FROM nginx:1.29-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist /usr/share/nginx/html
EXPOSE 80
