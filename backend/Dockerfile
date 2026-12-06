# syntax=docker/dockerfile:1

# ---------- Compilación y pruebas ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# "package" ejecuta las pruebas unitarias: si fallan, la imagen no se construye.
# La caché de ~/.m2 se reutiliza entre construcciones (BuildKit).
RUN --mount=type=cache,target=/root/.m2 mvn -B package

# ---------- Imagen de ejecución ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 1001 cronos
COPY --from=build /app/target/*.jar app.jar
USER cronos
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
