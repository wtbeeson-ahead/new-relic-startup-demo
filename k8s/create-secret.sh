#!/bin/sh
# Creates (or updates) the nr-bench namespace's New Relic license secret from
# the repo-root .env file. Never commit the license key itself into a YAML
# manifest - this script keeps it out of version control.
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
ROOT_DIR="$(dirname "$SCRIPT_DIR")"
ENV_FILE="$ROOT_DIR/.env"

if [ ! -f "$ENV_FILE" ]; then
  echo "Could not find .env at $ENV_FILE" >&2
  exit 1
fi

# shellcheck disable=SC1090
. "$ENV_FILE"

if [ -z "$NEW_RELIC_LICENSE" ]; then
  echo "NEW_RELIC_LICENSE is not set in $ENV_FILE" >&2
  exit 1
fi

kubectl apply -f "$SCRIPT_DIR/namespace.yaml"

kubectl create secret generic newrelic-license \
  --namespace nr-bench \
  --from-literal=license-key="$NEW_RELIC_LICENSE" \
  --dry-run=client -o yaml | kubectl apply -f -

echo "Secret newrelic-license created/updated in namespace nr-bench."
