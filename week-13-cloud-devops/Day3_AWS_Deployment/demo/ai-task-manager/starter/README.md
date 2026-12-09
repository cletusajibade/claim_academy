# AI Task Manager — Week 13, Day 3: live on AWS

Day 2's pipeline now **deploys**: every green push to `main` ends with the new version live on
`https://<your domain>`, on an EC2 server with an RDS PostgreSQL database and HTTPS from Let's Encrypt.

```
push to main ─► API tests ┐
             └► Web checks┴─► images (ghcr.io, tag = commit SHA) ─► deploy (SSH → deploy.sh SHA) ─► smoke test https://DOMAIN/actuator/health
```

| What's new on Day 3 | Where |
|---|---|
| Server setup (Docker, Compose, swap) as EC2 user data | `deploy/server-setup.sh` |
| Production services: Caddy (HTTPS) + web + api, images from ghcr.io, RDS | `deploy/compose.prod.yaml`, `deploy/Caddyfile` |
| Deploy one version + health check (rollback = an older SHA) | `deploy/deploy.sh` |
| The secrets file template (the real one exists ONLY on the server) | `deploy/env.production.example` |
| The `deploy` job, GitHub environment `production` | `.github/workflows/pipeline.yml` |
| The AWS steps, in order | `DEPLOY.md` |
| Your problems and fixes | `TROUBLESHOOTING.md` |

Environments at a glance:

| | Laptop (dev) | Docker on laptop | Production (AWS) |
|---|---|---|---|
| Start | `mvn spring-boot:run` + `npm run dev` | `docker compose up --build` | pipeline, or `deploy.sh <sha>` |
| Profile | default | `prod` | `prod` |
| Database | H2 in memory | Postgres container | RDS PostgreSQL |
| Secrets | IntelliJ run config | `.env` (laptop) | `/opt/taskmanager/.env` (server, `chmod 600`) |
| URL | http://localhost:5173 | http://localhost:3000 | https://DOMAIN |
