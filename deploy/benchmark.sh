#!/bin/bash
# Benchmarks pod spin-up time (creationTimestamp -> Ready) for boot-small,
# boot-medium, and boot-complex, each with New Relic disabled and enabled.
#
# Prerequisites:
#   - minikube running, images built and loaded into minikube (see k8s/README.md)
#   - k8s/create-secret.sh already run (newrelic-license secret exists)
#
# Usage:
#   deploy/benchmark.sh [RUNS_PER_COMBO]
#
# Output:
#   deploy/results/results.csv (appended) and a summary table on stdout.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
ROOT_DIR="$(dirname "$SCRIPT_DIR")"
RESULTS_DIR="$SCRIPT_DIR/results"
RESULTS_CSV="$RESULTS_DIR/results.csv"
NAMESPACE="nr-bench"
RUNS="${1:-10}"
APPS=(boot-small boot-medium boot-complex)
MODES=(false true)

mkdir -p "$RESULTS_DIR"
if [ ! -f "$RESULTS_CSV" ]; then
  echo "app,new_relic_enabled,run,pod_name,created_ts,ready_ts,spinup_seconds" > "$RESULTS_CSV"
fi

wait_for_ready() {
  local pod_name="$1"
  local timeout_s=120
  local start_s=$SECONDS
  while [ $((SECONDS - start_s)) -lt "$timeout_s" ]; do
    local ready
    ready=$(kubectl get pod "$pod_name" -n "$NAMESPACE" -o jsonpath='{.status.conditions[?(@.type=="Ready")].status}' 2>/dev/null || true)
    if [ "$ready" = "True" ]; then
      return 0
    fi
    sleep 0.2
  done
  echo "Timed out waiting for $pod_name to become Ready" >&2
  return 1
}

run_one() {
  local app="$1"
  local nr_enabled="$2"
  local run_idx="$3"
  local pod_name="${app}-nr-${nr_enabled}-${run_idx}-$$"

  POD_NAME="$pod_name" NEW_RELIC_ENABLED="$nr_enabled" \
    envsubst < "$ROOT_DIR/k8s/pods/${app}-pod.yaml.tmpl" | kubectl apply -f - >/dev/null

  wait_for_ready "$pod_name"

  local created_ts ready_ts spinup
  created_ts=$(kubectl get pod "$pod_name" -n "$NAMESPACE" -o jsonpath='{.metadata.creationTimestamp}')
  ready_ts=$(kubectl get pod "$pod_name" -n "$NAMESPACE" -o json | jq -r '.status.conditions[] | select(.type=="Ready") | .lastTransitionTime')

  spinup=$(python3 - "$created_ts" "$ready_ts" <<'EOF'
import sys
from datetime import datetime

fmt = "%Y-%m-%dT%H:%M:%SZ"
created = datetime.strptime(sys.argv[1], fmt)
ready = datetime.strptime(sys.argv[2], fmt)
print((ready - created).total_seconds())
EOF
)

  echo "$app,$nr_enabled,$run_idx,$pod_name,$created_ts,$ready_ts,$spinup" >> "$RESULTS_CSV"
  echo "  run $run_idx: $app new_relic=$nr_enabled spinup=${spinup}s"

  kubectl delete pod "$pod_name" -n "$NAMESPACE" --now --wait=true >/dev/null 2>&1 || true
}

echo "Running $RUNS iterations per app/mode combo..."
for app in "${APPS[@]}"; do
  for mode in "${MODES[@]}"; do
    echo "== $app (NEW_RELIC_ENABLED=$mode) =="
    for i in $(seq 1 "$RUNS"); do
      run_one "$app" "$mode" "$i"
    done
  done
done

echo ""
echo "Summary (seconds):"
python3 - "$RESULTS_CSV" <<'EOF'
import csv
import statistics
import sys
from collections import defaultdict

groups = defaultdict(list)
with open(sys.argv[1]) as f:
    for row in csv.DictReader(f):
        groups[(row["app"], row["new_relic_enabled"])].append(float(row["spinup_seconds"]))

print(f"{'app':<14}{'new_relic':<12}{'n':<5}{'min':<8}{'mean':<8}{'median':<8}{'max':<8}")
for (app, nr), values in sorted(groups.items()):
    print(f"{app:<14}{nr:<12}{len(values):<5}"
          f"{min(values):<8.3f}{statistics.mean(values):<8.3f}"
          f"{statistics.median(values):<8.3f}{max(values):<8.3f}")
EOF
