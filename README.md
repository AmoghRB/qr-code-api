# QR Code API: CI/CD pipeline and Kubernetes deployment

DevOps self-learning activity (24CIAEC59), RIT Bangalore.

A small Spring Boot REST API that makes QR codes and reads them back. It is taken
through Git, Maven, Jenkins, Ansible, Docker and Kubernetes.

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
