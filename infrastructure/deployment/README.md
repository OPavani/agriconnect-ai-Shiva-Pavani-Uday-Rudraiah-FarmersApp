# Azure Deployment Blueprint

Recommended Azure target topology for staging and production:

| Component | Azure Service | Notes |
|-----------|---------------|-------|
| Backend API | Azure Container Apps (or AKS) | Containerized Spring Boot 3 / Java 21 image from `backend/Dockerfile` |
| Database | Azure Database for PostgreSQL – Flexible Server | Enable `postgis`, `vector`, `pgcrypto`, `uuid-ossp` in server allowlist |
| Cache / Rate Limits | Azure Cache for Redis | TLS enabled on port 6380 |
| Object Storage | Azure Blob Storage | Private container for crop photos, shop licences, voice recordings |
| Secrets | Azure Key Vault | `JWT_SECRET`, DB password, SMS/LLM/Telephony keys |
| Observability | Azure Monitor + OpenTelemetry / Managed Grafana | Structured JSON logs + `/actuator/prometheus` |
| Admin Portal | Azure Static Web Apps | React/Vite build artifact from `admin-portal/` |
| Mobile Distribution | Google Play (Internal / Production) | Signed Android App Bundles for Farmer and Shop apps |

Configure all secrets via environment variables or Key Vault references; never embed secrets in Docker images.
