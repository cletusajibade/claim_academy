# =====================================================================
# Task Manager API image (Week 13 Day 1). Build:  docker build -t task-manager-api ./api
# Multi-stage: stage 1 has Maven + a full JDK to BUILD the jar,
#              stage 2 has only a JRE to RUN it (smaller, fewer tools for an attacker).
# =====================================================================

# ---------- Stage 1: build ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# 1. Copy ONLY the pom and download dependencies. This layer is cached:
#    it is rebuilt only when pom.xml changes, not on every code change.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# 2. Now the code. Tests are skipped HERE because the CI pipeline runs them before building the image.
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Stage 2: run ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# Never run as root inside the container
RUN useradd --system --uid 10001 app \
    && mkdir -p /app/model-cache \
    && chown app /app/model-cache
USER app

COPY --from=build /build/target/*.jar app.jar

# Documentation only: the app listens on 8080 (ports are published with -p or in compose)
EXPOSE 8080

# Use at most 75% of the container's memory for the Java heap (override with -e JAVA_OPTS=...)
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
