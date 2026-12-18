# QR Code API: CI/CD pipeline and Kubernetes deployment

DevOps self-learning activity (24CIAEC59), RIT Bangalore.

A small Spring Boot REST API that makes QR codes and reads them back. It is taken
through Git, Maven, Jenkins, Ansible, Docker and Kubernetes.

## Screenshots

| Web page (running on Kubernetes) | Jenkins pipeline |
|---|---|
| ![QR Code API web page](docs/screenshots/k8s_app_browser.png) | ![Jenkins stage view](docs/screenshots/jenkins_job_stage_view.png) |

| Ansible sets up the server | Liveness probe restarts a broken pod |
|---|---|
| ![Ansible playbook run](docs/screenshots/term_04_ansible_first_run.png) | ![Kubernetes liveness probe](docs/screenshots/term_11_k8s_liveness_probe.png) |

## Endpoints

| Method | Path | What it does |
|---|---|---|
| GET | `/qr?text=hello&size=300` | Returns the QR code as a PNG (size 100–1000 px) |
| POST | `/qr/decode` (multipart `file`) | Returns `{"text": "..."}` read from an uploaded QR image |
| GET | `/version` | App version, build time and which host or pod answered |
| GET | `/actuator/health/liveness`, `/actuator/health/readiness` | Health checks used by the Kubernetes probes |
| GET | `/` | Small web page to try it in a browser |

## Build and run locally

```bash
mvn clean package
java -jar target/qr-code-api.jar --server.port=8085
curl -o hello.png "http://localhost:8085/qr?text=Hello"
curl -F "file=@hello.png" http://localhost:8085/qr/decode
```

## Pipeline

1. **Git**: feature branches merged into `main`.
2. **Maven** builds `target/qr-code-api.jar` (`pom.xml`).
3. **Jenkins** (`Jenkinsfile`) polls Git every minute, then runs Test, Build and Archive. The Test stage is the CI enhancement.
4. **Ansible** (`ansible/`) sets up an Ubuntu host: installs Java, copies the JAR and runs it as a service. It uses a variable (`app_port`), a handler and the `qr_app` role.
5. **Docker** (`Dockerfile`) packages the JAR into `qr-code-api:1.0.0`.
6. **Kubernetes** (`k8s/`): a ConfigMap, a Deployment with 3 replicas plus liveness and readiness probes (the deployment enhancement), and a NodePort Service on 30080.

## Run Component 2

```bash
# Ansible: the server is a Docker container
docker build -t qr-ansible-host:22.04 -f ansible/Dockerfile.host ansible
docker run -d --name qr-host -p 8086:8086 qr-ansible-host:22.04
ansible-playbook -i ansible/inventory ansible/playbook.yml
curl http://localhost:8086/version

# Kubernetes
minikube start
docker build -t qr-code-api:1.0.0 .
minikube image load qr-code-api:1.0.0
kubectl apply -f k8s/
kubectl get pods -l app=qr-code-api
kubectl scale deployment qr-code-api --replicas=5
minikube service qr-code-api --url
```
