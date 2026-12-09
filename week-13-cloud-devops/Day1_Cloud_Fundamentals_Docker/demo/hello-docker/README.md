# hello-docker (Week 13, Day 1) — live coding

The smallest Spring Boot app to put in a container: `GET /api/hello` returns a greeting, the
host name (in Docker: the container id) and how many visits are stored in the database.

| Run it | Database | Greeting |
|---|---|---|
| `mvn spring-boot:run` | H2 in memory | "Hello from my laptop" |
| `docker run -p 8080:8080 -e GREETING=Hi hello-docker` | H2 in memory (inside the container) | "Hi" |
| `docker compose up --build` | PostgreSQL in its own container, data in a volume | "Hello from Docker Compose" |

Every setting comes from an environment variable with a default (`${GREETING:Hello from my laptop}`):
the SAME image runs everywhere, only the variables change.

**Teach it with `STEPS.md`.** Needs Docker Desktop running. No API key.
