# Starter — Week 13 Day 1: the Task Manager in containers

Already done for you (read it, don't type it):
- PostgreSQL driver in `api/pom.xml` and the `prod` profile in `application-prod.properties`
- `web/Dockerfile` and `web/nginx.conf` (React build served by nginx, `/api` forwarded to the API)
- `api/.dockerignore`, `web/.dockerignore`, `.env.example`
- Stage 2 of `api/Dockerfile`, and the `web` service in `compose.yaml`

You write (search for `>> TODO`):

| TODO | File | What |
|---|---|---|
| A | `api/Dockerfile` | stage 1 (Maven build, cached dependency layer) + copy the jar into stage 2 |
| B | `compose.yaml` | the `db` service: database, user, password, volume |
| C | `compose.yaml` | the `api` service: environment variables, wait for a healthy `db` |

Done when `docker compose up --build` starts 3 containers, http://localhost:3000 shows the tasks,
"Suggest" works, and after `docker compose down` + `up` your new tasks are still there.
