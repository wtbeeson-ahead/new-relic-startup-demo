# Build with a repo-root context, e.g.:
#   docker build -f boot-small/Dockerfile -t boot-small:bench .
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY boot-small/pom.xml .
RUN mvn -q -B -DskipTests dependency:go-offline || true
COPY boot-small/src src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/boot-small-*.jar app.jar
COPY deploy/newrelic-agent/newrelic.jar deploy/newrelic-agent/newrelic.yml /app/newrelic/
COPY boot-small/entrypoint.sh /app/entrypoint.sh
RUN chmod +x /app/entrypoint.sh

ENV NEW_RELIC_APP_NAME=boot-small
EXPOSE 8080
ENTRYPOINT ["/app/entrypoint.sh"]
