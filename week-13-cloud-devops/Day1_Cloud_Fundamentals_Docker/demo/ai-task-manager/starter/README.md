# AI Task Manager — Week 13, Day 1: in containers

The finished Spring AI Task Manager from Week 12, now packaged with **Docker**: one command starts
PostgreSQL, the Spring Boot API and the React app.

```
 browser ──► http://localhost:3000 ──► web (nginx: React files; /api/... forwarded) ──► api (Spring Boot :8080) ──► db (PostgreSQL :5432)
                                                                                         └─ volume: model-cache        └─ volume: db-data
```

| What's new on Day 1 | Where |
|---|---|
| PostgreSQL driver + `prod` profile (settings from environment variables) | `api/pom.xml`, `api/src/main/resources/application-prod.properties` |
| API image (multi-stage: Maven build → JRE run, non-root user) | `api/Dockerfile`, `api/.dockerignore` |
| Web image (Node build → nginx) + nginx config (`/api` → API, streaming on) | `web/Dockerfile`, `web/nginx.conf` |
| The 3 services, health check, volumes | `compose.yaml`, `.env.example` |

## Run
```bash
cp .env.example .env              # put your ANTHROPIC_API_KEY in .env (git ignores it)
docker compose up --build         # first start: downloads images + the embedding model (a few minutes)
open http://localhost:3000
docker compose logs -f api        # watch the API
docker compose down               # stop (data kept)   |  docker compose down -v  (data deleted)
```

Without Docker everything still works as in Week 12 (`mvn spring-boot:run` uses H2; `npm run dev`).
`mvn test` needs no key, no Docker and no database.
