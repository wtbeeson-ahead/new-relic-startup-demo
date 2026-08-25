#!/bin/sh
# Entrypoint that conditionally attaches the New Relic Java agent based on
# the NEW_RELIC_ENABLED environment variable. This lets the same image be
# used for both "with New Relic" and "without New Relic" benchmark runs.
set -e

JAVA_OPTS="${JAVA_OPTS:-}"

if [ "${NEW_RELIC_ENABLED:-false} " = "true " ]; then
  JAVA_OPTS="$JAVA_OPTS -javaagent:/app/newrelic/newrelic.jar"
  JAVA_OPTS="$JAVA_OPTS -Dnewrelic.config.license_key=${NEW_RELIC_LICENSE_KEY:-}"
  JAVA_OPTS="$JAVA_OPTS -Dnewrelic.config.app_name=${NEW_RELIC_APP_NAME:-app}"
  # Set to false to load the agent but suppress reporting to New Relic's
  # collector, isolating "agent overhead" from "network handshake overhead".
  JAVA_OPTS="$JAVA_OPTS -Dnewrelic.config.agent_enabled=${NEW_RELIC_AGENT_REPORTING:-true}"
fi

exec java $JAVA_OPTS -jar /app/app.jar
