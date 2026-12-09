# =====================================================================
# Task Manager API image (Week 13 Day 1). Build:  docker build -t task-manager-api ./api
# Multi-stage: stage 1 has Maven + a full JDK to BUILD the jar,
#              stage 2 has only a JRE to RUN it (smaller, fewer tools for an attacker).
# =====================================================================

# ---------- Stage 1: build ----------
# >> TODO A1: start from maven:3.9-eclipse-temurin-17, name this stage "build", work in /build
# >> TODO A2: copy ONLY pom.xml, then run "mvn -B -q dependency:go-offline" (a cached layer)
# >> TODO A3: copy src, then "mvn -B -q package -DskipTests" (the pipeline runs the tests)


# ---------- Stage 2: run ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# Never run as root inside the container
RUN useradd --system --uid 10001 app \
    && mkdir -p /app/model-cache \
    && chown app /app/model-cache
USER app

# >> TODO A4: copy the jar from the "build" stage (/build/target/*.jar) to app.jar

EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
