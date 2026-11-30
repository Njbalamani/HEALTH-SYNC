FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
RUN apt-get update && apt-get install -y --no-install-recommends maven && rm -rf /var/lib/apt/lists/*
COPY pom.xml ./
RUN mvn -B -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
RUN groupadd --system healthsync && useradd --system --gid healthsync --create-home --home-dir /app healthsync
WORKDIR /app
COPY --from=build /workspace/target/*.jar /app/healthsync.jar
RUN mkdir -p /app/storage/documents && chown -R healthsync:healthsync /app
USER healthsync
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/healthsync.jar"]
