# Build with a repo-root context, e.g.:
#   docker build -f boot-medium/Dockerfile -t boot-medium:bench .
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY boot-medium/pom.xml .
RUN mvn -q -B -DskipTests dependency:go-offline || true
COPY boot-medium/src src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/boot-medium-*.jar app.jar
COPY deploy/newrelic-agent/newrelic.jar deploy/newrelic-agent/newrelic.yml /app/newrelic/
COPY boot-medium/entrypoint.sh /app/entrypoint.sh
RUN chmod +x /app/entrypoint.sh

ENV NEW_RELIC_APP_NAME=boot-medium
EXPOSE 8080
ENTRYPOINT ["/app/entrypoint.sh"]
