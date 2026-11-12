qr_app
======

Installs the Java 17 runtime on an Ubuntu host, copies the QR Code API JAR built by
Maven, installs it as a service and checks that `/actuator/health` reports UP.

Role variables (defaults/main.yml)
----------------------------------

| Variable | Default | Meaning |
|---|---|---|
| `app_name` | `qr-code-api` | Service and JAR name |
| `app_port` | `8080` | Port the app listens on (the playbook sets 8086) |
| `app_dir` | `/opt/qr-code-api` | Where the JAR is copied |
| `qr_default_size` | `300` | QR size in pixels when the request gives none |

Handler
-------

`Restart qr-code-api` runs only when the JAR or the service script changed.
