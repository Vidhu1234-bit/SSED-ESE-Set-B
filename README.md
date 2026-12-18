# Online Food Ordering System — SSED ESE Set B

**Student Name:** Vidhu Srivastava  
**Roll Number:** 2400291530209  
**Course:** AI316B — Software System Engineering and DevOps  
**GitHub Fork:** https://github.com/Vidhu1234-bit/SSED-ESE-Set-B  
**Upstream Repository:** https://github.com/atindeRR/SSED-ESE-Set-B  

---

## 1. Project Overview

This project implements **Q1 (Docker Containerization & Kubernetes Deployment)** and **Q2 (Prometheus Monitoring, Grafana Dashboarding & Latency Alerting)** for the **Online Food Ordering System (Campus Eats)**. Customers can browse the demo menu, submit demo orders, and persist order records in MySQL, while Prometheus and Grafana monitor request rate, 95th percentile latency, 5xx errors, and Pod availability.

## 2. Technology Stack

- **Frontend:** Angular 18 (standalone app) served via Nginx (`nginx:1.27-alpine`)
- **Backend:** Java 17 + Spring Boot 3.3.5 + Spring Boot Actuator + Micrometer Prometheus Registry + Spring JDBC
- **Database:** MySQL 8.0 with PersistentVolumeClaim (`1Gi`)
- **Containerization:** Docker multi-stage builds
- **Orchestration:** Kubernetes (`kind-ssed-cluster`, namespace `food-ordering`)
- **Monitoring & Alerting:** Prometheus (`prom/prometheus:v2.54.1`) + Grafana (`grafana/grafana:11.2.2`)

## 3. Architecture Diagram

```text
  User Browser (http://localhost:8081 or NodePort :30081)
         │
         ▼
  ┌─────────────────────────┐
  │  Frontend (Nginx + UI)  │  (food-ordering/frontend, Port 80 -> NodePort 30081)
  │  /       -> Angular SPA │
  │  /api/*  -> proxy_pass  │
  └────────────┬────────────┘
               │ HTTP (Kubernetes DNS: backend:8080)
               ▼
  ┌─────────────────────────┐      JDBC (mysql:3306/food)     ┌───────────────────┐
  │  Backend (Spring Boot)  │ ──────────────────────────────► │   MySQL 8.0 DB    │
  │  /api/menu, /api/orders │                                 │  PVC: mysql-pvc   │
  │  /health                │                                 │  (1Gi, standard)  │
  │  /actuator/prometheus   │                                 └───────────────────┘
  └────────────▲────────────┘
               │ Scrape every 15s (backend.food-ordering.svc.cluster.local:8080)
  ┌────────────┴────────────┐       PromQL Datasource         ┌───────────────────┐
  │   Prometheus (:9090)    │ ◄────────────────────────────── │  Grafana (:3000)  │
  │   NodePort: 30090       │                                 │  NodePort: 30300  │
  └─────────────────────────┘                                 └───────────────────┘
```

## 4. Prerequisites

- Docker Desktop (Docker Engine v29+)
- Kubernetes cluster (`kind` / `minikube` / Docker Desktop Kubernetes) with `kubectl`
- Docker Hub account (`vidhu273001`)

## 5. Repository Structure

```text
SSED-ESE-Set-B/
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/edu/lab/food/
│       │   ├── FoodApiApplication.java
│       │   └── MenuController.java
│       └── resources/application.properties
├── frontend/
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   ├── angular.json
│   └── src/
├── k8s/
│   ├── 00-namespace.yaml
│   ├── 01-configmap.yaml
│   ├── 02-secret.yaml
│   ├── 03-database-pvc.yaml
│   ├── 04-database.yaml
│   ├── 05-backend.yaml
│   ├── 06-frontend.yaml
│   ├── 07-ingress.yaml
│   └── monitoring/
│       ├── prometheus.yaml
│       └── grafana.yaml
├── prometheus/
│   └── prometheus.yml
├── grafana/dashboards/
│   └── food-ordering-performance.json
├── evidence/
│   ├── q1/
│   ├── q2/
│   └── verification/
├── .env.example
├── .gitignore
└── README.md
```

## 6. Docker Image Names and Tags

- **Backend:** `vidhu273001/food-ordering-backend:1.0.0`
- **Frontend:** `vidhu273001/food-ordering-frontend:1.0.0`

## 7. Docker Build & Push Commands

```bash
# Build multi-stage images
docker build -t vidhu273001/food-ordering-backend:1.0.0 ./backend
docker build -t vidhu273001/food-ordering-frontend:1.0.0 ./frontend

# Push to Docker Hub
docker push vidhu273001/food-ordering-backend:1.0.0
docker push vidhu273001/food-ordering-frontend:1.0.0
```

## 8. Kubernetes Deployment Instructions

```bash
# Deploy Q1 application stack
kubectl apply -f k8s/

# Deploy Q2 monitoring stack (Grafana dashboard ConfigMap + Prometheus + Grafana)
kubectl create configmap grafana-dashboard-json \
  --from-file=grafana/dashboards/food-ordering-performance.json \
  -n food-ordering --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -f k8s/monitoring/

# Verify rollouts
kubectl rollout status deployment/mysql -n food-ordering
kubectl rollout status deployment/backend -n food-ordering
kubectl rollout status deployment/frontend -n food-ordering
kubectl rollout status deployment/prometheus -n food-ordering
kubectl rollout status deployment/grafana -n food-ordering
```

## 9. Namespace and Resource Information

All resources run in namespace **`food-ordering`**:
- **Deployments:** `mysql`, `backend`, `frontend`, `prometheus`, `grafana`
- **Services:**
  - `mysql` (`ClusterIP`, port `3306`)
  - `backend` (`ClusterIP`, port `8080`)
  - `frontend` (`NodePort`, port `80:30081`)
  - `prometheus` (`NodePort`, port `9090:30090`)
  - `grafana` (`NodePort`, port `3000:30300`)
- **ConfigMap:** `food-ordering-config` (`MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_DATABASE`, `SERVER_PORT`, `SPRING_DATASOURCE_URL`)
- **Secret:** `food-ordering-secret` (`MYSQL_ROOT_PASSWORD`, `MYSQL_USER`, `MYSQL_PASSWORD`)
- **Resource Limits & Probes:** Backend & Frontend configure CPU/Memory requests and limits, plus HTTP liveness/readiness probes (`/health` for backend, `/` for frontend).

## 10. Secret Configuration Instructions

`k8s/02-secret.yaml` and `.env.example` contain safe placeholder values (`change-me`, `change-root-me`). For custom credentials in local environments, copy to `k8s/02-secret.local.yaml` (gitignored) or create directly:

```bash
kubectl create secret generic food-ordering-secret \
  --from-literal=MYSQL_ROOT_PASSWORD='<your-root-password>' \
  --from-literal=MYSQL_USER='food' \
  --from-literal=MYSQL_PASSWORD='<your-password>' \
  -n food-ordering
```

## 11. MySQL Persistence Instructions

- `k8s/03-database-pvc.yaml` requests `1Gi` (`ReadWriteOnce`) using the cluster default `standard` StorageClass (`rancher.io/local-path` in Kind).
- Mounted at `/var/lib/mysql` in the `mysql` Deployment (`strategy: Recreate`).
- Tested by submitting an order (`POST /api/orders`), deleting the `mysql` Pod (`kubectl delete pod -l app=mysql -n food-ordering`), waiting for rollout, and verifying `GET /api/orders` still returns the persisted record.

## 12. Frontend Application URL

Using `kubectl port-forward`:
```bash
kubectl port-forward svc/frontend 8081:80 -n food-ordering
```
- **Local URL:** `http://localhost:8081` (or `http://localhost:30081` via NodePort)

*(Local URLs are accessible only on the host machine running the cluster/port-forward.)*

## 13. Backend API URLs

Via Nginx proxy (`http://localhost:8081`) or direct backend port-forward (`kubectl port-forward svc/backend 8082:8080 -n food-ordering`):
- `GET /api/menu` — Returns menu items (supports optional `?delayMs=` for controlled latency testing)
- `POST /api/orders` — Submits a demo order and persists it to MySQL
- `GET /api/orders` — Lists persisted orders from MySQL
- `GET /health` — Backend liveness/readiness probe (`{"status":"ok"}`)
- `GET /actuator/prometheus` — Micrometer Prometheus metrics (including `http_server_requests_seconds_bucket`)

## 14. Prometheus Setup and URL

```bash
kubectl port-forward svc/prometheus 9091:9090 -n food-ordering
```
- **Local URL:** `http://localhost:9091`
- **Targets URL:** `http://localhost:9091/targets` (`food-ordering-spring` scraping `backend.food-ordering.svc.cluster.local:8080/actuator/prometheus` every `15s`)

## 15. Grafana Setup and URL

```bash
kubectl port-forward svc/grafana 3001:3000 -n food-ordering
```
- **Local URL:** `http://localhost:3001` (default credentials: `admin` / `admin`)
- Provisioned datasource: `Prometheus` (`http://prometheus.food-ordering.svc.cluster.local:9090`)

## 16. PromQL Queries & Explanations

1. **HTTP Request Rate**
   ```promql
   sum(rate(http_server_requests_seconds_count[5m]))
   ```
   Computes the total per-second HTTP request rate across all endpoints over a 5-minute window.

2. **95th Percentile HTTP Response Latency**
   ```promql
   histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[5m])))
   ```
   Aggregates histogram buckets across all labels except `le` and estimates the 95th percentile response time in seconds. Enabled in Spring Boot via `management.metrics.distribution.percentiles-histogram.http.server.requests=true`.

3. **HTTP 5xx Response Rate**
   ```promql
   sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
   ```
   Measures the per-second rate of HTTP 5xx server error responses over a 5-minute window.

## 17. Grafana Dashboard Information

- **Title:** `Food Ordering Application Performance`
- **Exported JSON:** [food-ordering-performance.json](grafana/dashboards/food-ordering-performance.json)
- **Panels:**
  1. **HTTP Request Rate** (Time series, `reqps`)
  2. **95th Percentile HTTP Response Latency** (Time series, `s`)
  3. **HTTP 5xx Response Rate** (Time series, `reqps`)
  4. **Backend Pod Availability** (Stat panel using `up{job="food-ordering-spring"}`, since `kube-state-metrics` is not installed in the local Kind cluster)

## 18. Alert Rule Details

- **Rule Name:** `High 95th Percentile HTTP Latency` (Folder: `Food Ordering Alerts`)
- **Evaluation Interval:** `30s` | **Pending (`for`) Duration:** `2m`
- **Condition:**
  - Query A (`p95` latency): `histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[2m])))`
  - Query B (minimum traffic guard): `sum(rate(http_server_requests_seconds_count[2m]))`
  - Expression C: `$A > 1 && $B > 0.05` (prevents false alerts when there is no traffic / `NaN` quantile)
- **Controlled Test:** Triggered by sending requests to `/api/menu?delayMs=1500` for >2 minutes, verified transition `Normal -> Pending -> Firing`, then stopped delay traffic and verified recovery to `Normal`.

## 19. Testing and Verification Commands

```bash
kubectl get all -n food-ordering
kubectl get pvc -n food-ordering
kubectl describe pods -n food-ordering
kubectl logs -n food-ordering deployment/backend
```

## 20. Evidence Directory

All command outputs, API responses, PromQL outputs, and alert state transitions are stored in [`evidence/`](evidence/):
- `evidence/q1/` — Docker builds/images, Kubernetes resources, PVC, ConfigMap/Secret, application & MySQL persistence
- `evidence/q2/` — `/actuator/prometheus`, Prometheus targets & PromQL outputs, Grafana datasource/dashboard, alert firing & recovery
- `evidence/verification/` — Final verification summary

## 21. Troubleshooting

- **MySQL table initialization race:** `MenuController` lazily ensures the `orders` table exists (`CREATE TABLE IF NOT EXISTS`) on `/api/orders` calls in addition to `@PostConstruct`, preventing startup race errors if the backend starts before MySQL is ready.
- **Missing histogram buckets:** Added `management.metrics.distribution.percentiles-histogram.http.server.requests=true` in `application.properties` so `http_server_requests_seconds_bucket` is exported.
- **NodePort conflict:** Port `30080` was already allocated in the existing cluster, so `frontend` uses NodePort `30081`.

## 22. GitHub Fork URL

https://github.com/Vidhu1234-bit/SSED-ESE-Set-B

## 23. Pull Request URL

_To be updated upon PR creation to `atindeRR/SSED-ESE-Set-B:master`._
