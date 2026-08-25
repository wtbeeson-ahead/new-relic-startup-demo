# Local Kubernetes Benchmark Setup

Compares pod spin-up time (creation -> Ready) for `boot-small`, `boot-medium`,
and `boot-complex`, each with the New Relic Java agent disabled and enabled.
See `plans/k8s-implementation.md` for the full design/rationale.

## 1. Start minikube

```bash
minikube start --driver=docker --cpus=4 --memory=4096
minikube addons enable metrics-server
```

## 2. Build images directly into minikube's Docker daemon

Run from the repo root (`New Relic Test/`):

```bash
eval $(minikube docker-env)

docker build -f boot-small/Dockerfile   -t boot-small:bench   .
docker build -f boot-medium/Dockerfile  -t boot-medium:bench  .
docker build -f boot-complex/Dockerfile -t boot-complex:bench .
```

(`imagePullPolicy: Never` in the pod templates assumes the images live in
minikube's own Docker daemon, which is why we `eval $(minikube docker-env)`
before building instead of pushing to a registry.)

## 3. Create the namespace + New Relic license secret

```bash
k8s/create-secret.sh
```

This reads `NEW_RELIC_LICENSE` from the repo-root `.env`, creates the
`nr-bench` namespace, and stores the key in a `newrelic-license` Secret. The
real key is never written into a committed YAML file.

## 4. Sanity-check one pod manually (optional)

```bash
POD_NAME=boot-small-manual-test NEW_RELIC_ENABLED=false \
  envsubst < k8s/pods/boot-small-pod.yaml.tmpl | kubectl apply -f -

kubectl get pod boot-small-manual-test -n nr-bench -w
kubectl port-forward -n nr-bench pod/boot-small-manual-test 8080:8080
curl localhost:8080/api/cities

kubectl delete pod boot-small-manual-test -n nr-bench
```

Repeat with `NEW_RELIC_ENABLED=true` and check the pod logs for the agent
starting up (`kubectl logs -n nr-bench <pod>`), and cross-check in the New
Relic APM UI under the app name `boot-small-true` (app names are suffixed
with the enabled flag so both modes show up as distinct apps in New Relic).

## 5. Run the full benchmark

```bash
deploy/benchmark.sh 10   # 10 runs per app/mode combo (60 pods total)
```

Results are appended to `deploy/results/results.csv`
(`app,new_relic_enabled,run,pod_name,created_ts,ready_ts,spinup_seconds`),
and a min/mean/median/max summary table is printed at the end.

## Isolating agent overhead vs. network handshake overhead

To measure the agent's startup cost without any live network handshake back
to New Relic, set `NEW_RELIC_AGENT_REPORTING=false` as an extra env var on a
pod (in addition to `NEW_RELIC_ENABLED=true`) — the entrypoint script passes
this through as `-Dnewrelic.config.agent_enabled`, which loads the
`-javaagent` but suppresses the initial connect/harvest to New Relic's
collector.
