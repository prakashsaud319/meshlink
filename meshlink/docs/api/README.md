# API specification

The FastAPI service generates OpenAPI at `/openapi.json` and Swagger UI at `/docs`. `openapi.json` in this directory is a checked-in snapshot generated from the code, not a separate source of truth. Its endpoints store organisation data and opaque sync objects. The server does not verify end-to-end signatures or claim device delivery.
