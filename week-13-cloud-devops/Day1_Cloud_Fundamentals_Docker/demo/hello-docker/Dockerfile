# ---------- Stage 1: build the jar (Maven + JDK) ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline       # cached until pom.xml changes
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Stage 2: run the jar (JRE only) ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
USER app
COPY --from=build /build/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
