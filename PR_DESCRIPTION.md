# Complete SSED ESE Set B — Kubernetes Deployment and Monitoring

## Student Details
- **Name:** Vidhu Srivastava
- **University Roll Number:** 2400291530209
- **Branch / Section:** CSE (AIML) — Section C
- **GitHub Fork:** https://github.com/Vidhu1234-bit/SSED-ESE-Set-B
- **Working Branch:** `feature/set-b-completion`

## Summary of Completed Tasks

### Q1 — Containerization & Kubernetes Deployment (50 Marks)
- **Dockerfiles:** Multi-stage `backend/Dockerfile` (Maven + JRE 17 Alpine) and `frontend/Dockerfile` (Node 22 Alpine + Nginx 1.27 Alpine).
- **Published Images:**
  - `vidhu273001/food-ordering-backend:1.0.0`
  - `vidhu273001/food-ordering-frontend:1.0.0`
- **Kubernetes Manifests (`k8s/`):**
  - Namespace `food-ordering`
  - `food-ordering-config` ConfigMap & `food-ordering-secret` Secret (safe template placeholders)
  - `mysql-pvc` (1Gi, `Bound` on `standard` StorageClass)
  - Deployments & Services for `mysql` (ClusterIP:3306), `backend` (ClusterIP:8080), and `frontend` (NodePort:30081 + Ingress)
  - CPU/memory requests & limits and `/health` liveness/readiness probes on backend
- **Application & Persistence Verification:**
  - Verified `GET /api/menu`, `POST /api/orders`, `GET /api/orders`, `GET /health`, and MySQL data persistence across `mysql` Pod deletion/restart.

### Q2 — Performance Monitoring, Dashboarding & Alerting (50 Marks)
- **Metrics & Prometheus:**
  - Enabled `http_server_requests_seconds_bucket` histogram metrics on `/actuator/prometheus`.
  - Deployed Prometheus (`k8s/monitoring/prometheus.yaml`) scraping `backend.food-ordering.svc.cluster.local:8080/actuator/prometheus` (`UP`).
  - Verified all three required PromQL queries (Request Rate, p95 Latency, 5xx Error Rate).
- **Grafana Dashboard:**
  - Provisioned `Prometheus` datasource and **Food Ordering Application Performance** dashboard (`grafana/dashboards/food-ordering-performance.json`) with 4 panels (Request Rate, p95 Latency, 5xx Rate, Backend Availability).
- **Alerting:**
  - Provisioned **High 95th Percentile HTTP Latency** alert rule (`p95 > 1s` with minimum traffic `> 0.05 req/s` for `2m`, `30s` evaluation interval).
  - Demonstrated alert firing and recovery using controlled latency traffic (`/api/menu?delayMs=1500`).

## Local Application & Monitoring URLs (via `kubectl port-forward`)
- **Frontend:** `http://localhost:8081` (or NodePort `30081`)
- **Backend Health:** `http://localhost:8082/health`
- **Prometheus Targets:** `http://localhost:9091/targets`
- **Grafana Dashboard:** `http://localhost:3001/d/food-ordering-perf/food-ordering-application-performance`

## Evidence Location
All verification logs, API outputs, PromQL results, and alert state transitions are recorded under [`evidence/`](evidence/).
