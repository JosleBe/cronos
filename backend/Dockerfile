# syntax=docker/dockerfile:1

# ---------- Compilación y pruebas ----------
FROM maven:3.9-eclipse-temurin-21 AS build
ARG MAVEN_ARGS=package
ENV MAVEN_OPTS="-Xms64m -Xmx256m -XX:MaxMetaspaceSize=256m -XX:ActiveProcessorCount=2"
WORKDIR /app
COPY pom.xml .
COPY src ./src
# "package" ejecuta las pruebas unitarias: si fallan, la imagen no se construye.
# La caché de ~/.m2 se reutiliza entre construcciones (BuildKit).
RUN --mount=type=cache,target=/root/.m2 mvn -B ${MAVEN_ARGS}

# ---------- Imagen de ejecución ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN apt-get update -qq && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
RUN useradd --system --uid 1001 cronos
COPY --from=build /app/target/*.jar app.jar
USER cronos
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
