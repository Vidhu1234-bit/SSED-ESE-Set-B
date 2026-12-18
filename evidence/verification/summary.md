# Verification Summary — SSED ESE Set B

| Category | Check | Status |
|---|---|---|
| Docker | Multi-stage `frontend/Dockerfile` & `backend/Dockerfile` builds | **PASS** |
| Docker | Images pushed (`vidhu273001/food-ordering-backend:1.0.0`, `vidhu273001/food-ordering-frontend:1.0.0`) | **PASS** |
| Kubernetes | `food-ordering` Namespace, ConfigMap, Secret (placeholder template), 1Gi PVC (`Bound`) | **PASS** |
| Kubernetes | `mysql`, `backend`, `frontend` Deployments (`1/1 Ready`), ClusterIP/NodePort Services | **PASS** |
| Kubernetes | Resource requests/limits & `/health` liveness/readiness probes | **PASS** |
| Application | Frontend UI loads, `GET /api/menu`, `POST /api/orders`, `GET /api/orders`, `GET /health` | **PASS** |
| Database | Order persistence across `mysql` Pod deletion & restart | **PASS** |
| Monitoring | `/actuator/prometheus` exposes `http_server_requests_seconds_bucket` | **PASS** |
| Monitoring | Prometheus target `food-ordering-spring` is `UP` | **PASS** |
| Monitoring | 3 official PromQL queries executed with live traffic | **PASS** |
| Dashboard | Grafana datasource + 4-panel `Food Ordering Application Performance` dashboard | **PASS** |
| Alerting | `High 95th Percentile HTTP Latency` (`> 1s for 2m`) tested (`Normal -> Pending -> Firing -> Normal`) | **PASS** |
| Cluster Exporter | `kube-state-metrics` Pod readiness metric (not installed in Kind; documented & covered via `up{job="food-ordering-spring"}`) | **NOT APPLICABLE** |
