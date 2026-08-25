# Kubernetes Containerization & New Relic Startup Benchmark Plan

Containerize `boot-small`, `boot-medium`, and `boot-complex` with a toggleable New Relic Java agent, deploy them to a local minikube cluster, and run a repeatable benchmark script that measures pod spin-up time (pod creation → Ready) for each app both with and without the agent, using kubectl timestamps as ground truth and New Relic APM data as a secondary cross-check.

## Implementation Steps

1. **Fetch New Relic Java agent**
   - Download `newrelic-java.zip` (New Relic Java agent) into `deploy/newrelic-agent/newrelic.jar` + a template `newrelic.yml` (license key templated via env var, app name templated per service).

2. **Dockerize each app** (`boot-small/Dockerfile`, `boot-medium/Dockerfile`, `boot-complex/Dockerfile`)
   - Multi-stage build: `maven:3.9-eclipse-temurin-17` (matches `java.version=17` in the poms) to run `mvn -q -DskipTests package`, then copy the jar into a slim `eclipse-temurin:17-jre` runtime stage.
   - Copy `newrelic.jar`/`newrelic.yml` into the image at `/app/newrelic/`.
   - Add a small `entrypoint.sh` that:
     - Reads `NEW_RELIC_ENABLED` (default `false`).
     - If `true`, appends `-javaagent:/app/newrelic/newrelic.jar -Dnewrelic.config.license_key=$NEW_RELIC_LICENSE -Dnewrelic.config.app_name=<app>` to `JAVA_OPTS`.
     - Execs `java $JAVA_OPTS -jar app.jar`.
   - This gives one image per app that can run in either mode via an env var — no need for separate versioned images.

3. **Kubernetes manifests** (new `k8s/` folder at the `New Relic Test` root)
   - `k8s/namespace.yaml` — dedicated `nr-bench` namespace.
   - `k8s/secret-newrelic.yaml` — Secret holding `NEW_RELIC_LICENSE` (sourced from `.env`, not committed with real values — use a `.env`-driven `kubectl create secret` command instead of a checked-in file with the real key).
   - Per app, a Pod template (not a Deployment) since we need fresh, individually-timed pod creations: `k8s/pods/boot-small-pod.yaml`, etc., parameterized with a `{{ENABLED}}` placeholder for `NEW_RELIC_ENABLED`, substituted at benchmark time via `envsubst`/`sed`. Readiness/liveness probes:
     - `boot-medium` and `boot-complex` have actuator — use `/actuator/health` probes.
     - `boot-small` has no actuator — use a TCP or simple HTTP root probe (need to check if it exposes a controller; will confirm during implementation and fall back to a TCP socket probe on the app port if not).
   - `k8s/metrics-server.yaml` note / `minikube addons enable metrics-server` for basic resource monitoring.

4. **minikube setup**
   - `minikube start --driver=docker --cpus=4 --memory=4096`
   - `minikube addons enable metrics-server`
   - Build images with `eval $(minikube docker-env)` (or `minikube image load`) so the cluster can pull local images without a registry.

5. **Benchmark script** (`deploy/benchmark.sh` or `deploy/benchmark.py`)
   - For each app in `{boot-small, boot-medium, boot-complex}` × each mode in `{nr-off, nr-on}`:
     - Render the pod manifest with the right `NEW_RELIC_ENABLED` value and a unique pod name/run id.
     - Record `kubectl apply` time, poll (`kubectl get pod -o json`) until `status.conditions[type=Ready].status=True`, compute delta between `metadata.creationTimestamp` and the Ready transition timestamp (and also container-started timestamp for a finer-grained view).
     - Repeat N times (default 10) per app/mode, delete the pod between runs.
     - Write raw results to `deploy/results/results.csv` (columns: app, nr_enabled, run, created_ts, ready_ts, spinup_seconds) and print a summary table (min/mean/median/max) per app/mode at the end.
   - Optional secondary check: after a run with `NEW_RELIC_ENABLED=true`, grep the pod logs for "Reporting to: New Relic" / query the New Relic APM UI manually to confirm the agent connected (documented as a manual verification step, not automated, since it requires live NR API access).

6. **Documentation**
   - Add a `k8s/README.md` (or extend root `AGENTS.md`) with exact commands to: build images, start minikube, create the secret, run the benchmark script, and read results.

## Files to Modify / Create
- `New Relic Test/boot-small/Dockerfile`, `.dockerignore`, `entrypoint.sh`
- `New Relic Test/boot-medium/Dockerfile`, `.dockerignore`, `entrypoint.sh`
- `New Relic Test/boot-complex/Dockerfile`, `.dockerignore`, `entrypoint.sh`
- `New Relic Test/deploy/newrelic-agent/newrelic.jar`, `newrelic.yml`
- `New Relic Test/k8s/namespace.yaml`
- `New Relic Test/k8s/pods/*.yaml` (templated)
- `New Relic Test/deploy/benchmark.sh`
- `New Relic Test/k8s/README.md`

## Verification
- [ ] `docker build` succeeds for all three apps.
- [ ] `minikube start` comes up healthy; `kubectl get nodes` shows Ready.
- [ ] Apply one pod per app manually with `NEW_RELIC_ENABLED=false` and confirm it reaches Ready and serves traffic (`kubectl port-forward` + curl).
- [ ] Apply one pod per app with `NEW_RELIC_ENABLED=true`, confirm the agent starts (log line / no crash) and adds startup overhead.
- [ ] Run the full benchmark script end-to-end for a small N (e.g. 3 runs) and confirm `results.csv` is populated with sane, non-zero spin-up times for all 6 combinations.

## Risks/Considerations
- Adding the New Relic Java agent as `-javaagent` will itself add measurable JVM startup overhead (agent class loading, initial handshake to New Relic's collector) — this is expected and is exactly what's being measured, but note that if the sandbox/minikube has no outbound internet, the agent may retry/block briefly trying to reach New Relic's endpoint, which could skew "with New Relic" numbers; may want an option to test with `-Dnewrelic.config.agent_enabled=false` (agent loaded but not reporting) as a control to isolate "agent overhead" vs "network handshake overhead".
- The New Relic license key currently lives in the repo's `.env` — it will be passed into the cluster via a Kubernetes Secret created from that `.env`, not committed in plaintext into any new YAML files.
- `boot-small` lacks Spring Boot Actuator, so its readiness probe will need a different mechanism than the other two apps; exact approach (HTTP root vs TCP) will be confirmed once its controllers are inspected during implementation.
- Pod-based (not Deployment-based) benchmarking is intentional for clean create→Ready timing per run, but means no self-healing; this is fine for a benchmarking workflow.
