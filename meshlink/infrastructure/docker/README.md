# Docker local development

`compose.yaml` defines PostgreSQL 17 + PostGIS 3.5, FastAPI and the Next.js dashboard on an isolated network. Only the API and dashboard bind to `127.0.0.1`. Copy `.env.example` to `.env` and set distinct random URL-safe values. Run `docker compose up --build` from this directory. There is no public deployment configuration. Docker Desktop was unavailable on the authoring computer; the container stack must be verified on a host with Docker.
