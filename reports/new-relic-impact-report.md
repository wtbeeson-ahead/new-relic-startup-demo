# New Relic Java Agent Impact on Kubernetes Pod Spin-Up Time

## Objective

Measure the wall-clock impact of attaching the New Relic Java APM agent
(`-javaagent`) on pod spin-up time — defined as the interval between
`Pod.metadata.creationTimestamp` and the `Ready` condition's
`lastTransitionTime` — for three Spring Boot applications of increasing
complexity: `boot-small`, `boot-medium`, and `boot-complex`.

## Environment

| Component | Version / Config |
|---|---|
| Host | macOS (Darwin 25.6.0), Apple Silicon (arm64) |
| Docker Desktop | 29.7.2, 10 CPUs / 15.84 GiB allocated to the Docker VM |
| minikube | v1.38.1, driver=docker |
| Kubernetes | server v1.28.3 (kubelet, kube-proxy v1.28.3), node OS Ubuntu 22.04.3 LTS, containerd/docker runtime docker://24.0.7 |
| Java | Eclipse Temurin 17 (build stage: `maven:3.9-eclipse-temurin-17`; runtime: `eclipse-temurin:17-jre`) |
| Spring Boot | 4.1.0 (parent POM) |
| New Relic Java agent | v9.3.0, pinned download from `download.newrelic.com` |
| Pod resource requests/limits | none set (BestEffort QoS) |

All three images were built directly into minikube's Docker daemon
(`eval $(minikube docker-env)`) and run with `imagePullPolicy: Never`, so
no registry pull time is included in any measurement.

## Method

For each app, a Kubernetes `Pod` (not a `Deployment`, to get a clean
create → Ready measurement per instance, `restartPolicy: Never`) was
created via `kubectl apply`, polled every 200ms until its `Ready`
condition became `True`, then deleted before the next run. This was
repeated 10 times per app per New Relic mode (60 pods total). Spin-up
time is `Ready.lastTransitionTime - metadata.creationTimestamp`
(second-resolution, per the Kubernetes API's timestamp format).

New Relic mode is controlled purely by the `NEW_RELIC_ENABLED` env var
read by each image's `entrypoint.sh`:

- `NEW_RELIC_ENABLED=false`: plain `java -jar app.jar`.
- `NEW_RELIC_ENABLED=true`: `java -javaagent:/app/newrelic/newrelic.jar
  -Dnewrelic.config.license_key=... -Dnewrelic.config.app_name=... -jar app.jar`.

The same container image is used for both modes; only the runtime flag
differs. Readiness is determined by:
- `boot-small`: TCP socket probe on port 8080 (no Actuator dependency present).
- `boot-medium` / `boot-complex`: HTTP `GET /actuator/health`.

No `livenessProbe` is configured for the benchmark pods — an early
liveness failure during the 10-40s startup window would kill a
`restartPolicy: Never` pod mid-measurement rather than restart it (this
was observed and fixed during verification; see Issues Found below).

Raw data: `deploy/results/results.csv` (60 rows). Full commands used
are documented in `k8s/README.md`.

## Results

| App | New Relic | n | Min (s) | Mean (s) | Median (s) | Max (s) | Std Dev (s) |
|---|---|---|---|---|---|---|---|
| boot-small | off | 10 | 10.0 | 10.5 | 10.0 | 12.0 | 0.71 |
| boot-small | on | 10 | 23.0 | 23.7 | 23.5 | 25.0 | 0.82 |
| boot-medium | off | 10 | 13.0 | 14.2 | 14.0 | 16.0 | 0.79 |
| boot-medium | on | 10 | 28.0 | 29.7 | 29.5 | 35.0 | 2.06 |
| boot-complex | off | 10 | 18.0 | 19.8 | 19.5 | 22.0 | 1.40 |
| boot-complex | on | 10 | 32.0 | 34.8 | 34.0 | 40.0 | 2.49 |

### New Relic overhead (mean spin-up, "on" minus "off")

| App | Baseline mean (s) | With NR mean (s) | Absolute delta (s) | Relative increase |
|---|---|---|---|---|
| boot-small | 10.5 | 23.7 | +13.2 | +125.7% |
| boot-medium | 14.2 | 29.7 | +15.5 | +109.2% |
| boot-complex | 19.8 | 34.8 | +15.0 | +75.8% |

Observations:
- The New Relic agent adds a roughly **constant absolute overhead of
  ~13-16 seconds** to pod readiness across all three apps, regardless of
  app complexity — consistent with the agent's fixed startup sequence
  (bytecode instrumentation setup, class-loading, and initial handshake
  attempt to New Relic's collector) rather than a cost that scales with
  the app's own bean/dependency graph.
- Because `boot-complex` already has a longer baseline startup
  (Quartz, Security, Thymeleaf, WebSocket, AOP, etc.), the same ~15s
  absolute overhead represents a *smaller relative* percentage increase
  (+76%) than for `boot-small` (+126%), even though the absolute agent
  cost is nearly identical across apps.
- Variance (std dev) is higher with the agent enabled (0.7-2.5s) than
  without (0.7-1.4s) for the two more complex apps, consistent with the
  agent performing extra I/O (attempted network calls to New Relic)
  during startup, whose latency is less deterministic than local JVM
  class loading.

## Threats to Validity

- **No CPU/memory requests or limits** are set on the benchmark pods.
  On a shared/loaded cluster node, CPU throttling could inflate JVM
  startup time non-deterministically for both modes; on this
  single-node, otherwise-idle minikube VM this was not observed to be a
  major factor (std devs are all under ~2.5s), but production-like
  benchmarking should pin `resources.requests`/`limits` to isolate this
  variable.
- **Single physical machine, single run of 10 iterations per
  combination.** Results reflect this machine's current CPU/disk
  state at time of testing, not a guaranteed production number.
  Re-running after the disk-space cleanup could shift absolute numbers;
  relative agent overhead is expected to be more stable than absolute
  times.
- **Second-resolution timestamps.** Kubernetes pod condition timestamps
  are RFC3339 with 1-second resolution, so individual measurements are
  ±1s quantized; this is why `spinup_seconds` values are always whole
  numbers. For n=10 the aggregate means/medians are still directionally
  reliable given the ~13-16s effect size, but sub-second precision
  should not be inferred from this data.

## Raw Data

See `deploy/results/results.csv` for all 60 individual pod
measurements (`app,new_relic_enabled,run,pod_name,created_ts,ready_ts,spinup_seconds`).

## Reproduction

```bash
# from New Relic Test/
eval $(minikube docker-env)
docker build -f boot-small/Dockerfile   -t boot-small:bench   .
docker build -f boot-medium/Dockerfile  -t boot-medium:bench  .
docker build -f boot-complex/Dockerfile -t boot-complex:bench .
k8s/create-secret.sh
deploy/benchmark.sh 10
```

See `k8s/README.md` for full setup details and manual verification steps.
