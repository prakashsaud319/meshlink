# Backend setup status

An optional FastAPI service now exists in `services/api`; see its README for local setup and its generated OpenAPI snapshot in `docs/api/openapi.json`. PostgreSQL 17/PostGIS 3.5, migration, API and dashboard are defined in `infrastructure/docker/compose.yaml`. The Android app has no dependency on this service and does not enable online sync automatically. The server stores opaque envelope and receipt bytes, but cannot verify application signatures or declare delivery. Use fictional development data only.

Local Python tests use an ignored venv and SQLite. Docker Desktop is not installed on this development computer. The full PostGIS/API/dashboard Compose stack passed a loopback smoke test on a disposable GitHub Actions Linux runner in run 48993683187; Windows-local startup is still unverified. No public deployment or organisation onboarding has occurred.
