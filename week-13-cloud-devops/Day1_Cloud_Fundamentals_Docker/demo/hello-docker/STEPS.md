# Live coding: Docker with a Spring Boot app, step by step

Finished files: `Dockerfile`, `.dockerignore`, `compose.yaml`. Start with only the Java code, then type them.
Docker Desktop must be running (`docker version` shows a Server section).

---

## Step 0 — Run it the old way (3 min)

```bash
mvn spring-boot:run
curl http://localhost:8080/api/hello
```

> Say: "This works on MY laptop because I have Java 17 and Maven. The server has neither.
> A container ships the app WITH its Java, so it runs the same everywhere."

---

## Step 1 — The first image: 4 lines (7 min)

Build the jar yourself first, then write a `Dockerfile` (no extension) next to `pom.xml`:

```bash
mvn -q package -DskipTests
```

```dockerfile
FROM eclipse-temurin:17-jre          # a small Linux + Java 17 (no JDK, no Maven)
WORKDIR /app                         # like "cd /app" inside the image
COPY target/*.jar app.jar            # our jar goes into the image
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
docker build -t hello-docker:1 .     # "." = the folder with the Dockerfile
docker images                        # our image, with its size
```

> Say: "An IMAGE is a frozen package: OS files + Java + our jar. Nothing runs yet."

---

## Step 2 — Run containers (8 min)

```bash
docker run -p 8080:8080 hello-docker:1       # Ctrl+C stops it
```

Call `/api/hello` (it prints the container id as `host`). Then in the background, with a name:

```bash
docker run -d --name hello -p 8080:8080 hello-docker:1
docker ps                    # running containers
docker logs -f hello         # the Spring Boot log (Ctrl+C stops following, not the app)
docker exec -it hello sh     # a shell INSIDE the container: ls /app, whoami, exit
docker stop hello && docker rm hello
```

> Draw: laptop port 8080 → container port 8080 (`-p HOST:CONTAINER`). Without `-p` the app
> runs but nobody outside the container can reach it.
> Ask: "Call it 3 times, stop it, start a new one. How many visits?" (back to 1: H2 lived in the container.)

---

## Step 3 — Same image, different settings (4 min)

```bash
docker run --rm -p 8080:8080 -e GREETING="Hello from a container" hello-docker:1
```

> Say: "`-e` sets an environment variable. `application.properties` reads `${GREETING:...}`.
> One image for laptop, staging and production: only the variables change. Never bake secrets into an image."

---

## Step 4 — Multi-stage: Docker builds the jar too (8 min)

Replace the Dockerfile with the finished one (two `FROM`s). Delete `target/` and build again:

```bash
docker build -t hello-docker:2 .
```

Then change the greeting text in `HelloController` and build again. Point at the output:
`dependency:go-offline` says **CACHED**; only the layers after `COPY src` run.

> Say: "Stage 1 has Maven and a JDK to BUILD. Stage 2 copies only the jar into a JRE image to RUN.
> Each line is a LAYER, cached until its inputs change. That's why we copy `pom.xml` before `src`:
> dependencies download once, not on every code change."

---

## Step 5 — `.dockerignore` and a non-root user (3 min)

Show `.dockerignore` (`target/`, `.env`, IDE files never go into the image) and the two lines:

```dockerfile
RUN useradd --system --uid 10001 app
USER app
```

`docker exec -it <container> whoami` → `app`, not `root`.

---

## Step 6 — Docker Compose: app + PostgreSQL (10 min)

Walk through `compose.yaml`: two services, `db` and `app`, one named volume.

```bash
docker compose up --build          # both containers, logs mixed together
curl http://localhost:8080/api/hello     # "database": "PostgreSQL"
docker compose ps
docker compose logs -f app
docker compose down                # containers gone ...
docker compose up -d               # ... visits keep counting: the data is in the VOLUME
docker compose down -v             # -v deletes the volume too: back to 0
```

> Say: "Inside Compose, containers find each other by SERVICE NAME: `jdbc:postgresql://db:5432`.
> `localhost` inside the app container means the app container itself, not your laptop and not the database.
> `depends_on` + `condition: service_healthy` waits for Postgres to be ready, not just started."

---

## Wrap-up (2 min)

| Word | Meaning |
|---|---|
| Image | The package (read-only): OS files + Java + our jar, built from a Dockerfile |
| Container | A running image. Many containers can come from one image |
| Layer | One Dockerfile step, cached |
| Registry | Where images are stored and shared (Docker Hub, GitHub Container Registry, Amazon ECR) |
| Volume | Data that outlives containers |
| Compose | Several containers + their network + volumes, described in one YAML file |

Next: the same ideas for the Task Manager (API + React + Postgres), then on Day 2 GitHub Actions builds these images for us.
