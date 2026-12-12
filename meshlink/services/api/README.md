# Optional MeshLink API

FastAPI service for **local development** of organisation records and optional encrypted-envelope storage. Android direct Nearby messaging remains independent and does not call this API. This service does not encrypt Android messages, verify application signatures, dispatch aid or mark destination delivery. Use fictional development records. No public deployment is configured.

## Local setup

From `meshlink/infrastructure/docker`, copy `.env.example` to `.env`, set two different long random URL-safe values, then run `docker compose up --build`. Bindings are loopback only: API `http://127.0.0.1:8000`, dashboard `http://127.0.0.1:3000`. Docker Desktop was not available on the development computer at implementation time, so the PostgreSQL/PostGIS container path still needs an actual run. The API also supports SQLite for isolated automated tests; production Compose uses PostGIS.

Generate a bootstrap token with a local password manager or secure random generator. The bootstrap endpoint works once:

```powershell
$headers = @{ 'X-Bootstrap-Token' = $env:MESHLINK_BOOTSTRAP_TOKEN }
$initial = Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8000/v1/bootstrap -Headers $headers -ContentType 'application/json' -Body '{"name":"Fictional test organisation"}'
$initial.admin_token
```

Copy the returned administrator token into the dashboard sign-in form. It is displayed only once by the API. Create manager/viewer keys in Access; register devices through Devices, then issue device-role keys through the API bound to their device IDs. Never commit or share real tokens. Revoke lost keys through `DELETE /v1/access-keys/{id}`.

## API surface

FastAPI serves interactive docs at `/docs` and generated OpenAPI at `/openapi.json`. A checked-in snapshot is in `docs/api/openapi.json`. Organisations have scoped access keys and device registrations; each device key is bound to one registered device. The sync endpoints accept bounded opaque base64 data. An envelope response says **stored_on_server**; a receipt response says **stored_unverified**. They are not cryptographic proofs. Verified end-to-end envelope construction, device-side sync and application receipt verification remain M3/M4 work.

Staff CRUD endpoints manage assistance records, resources and announcements. New resources are unverified. Organisation admins may mark a resource reviewed only when it has an observation time; this is **not official real-world verification**. Announcements start as drafts and require an admin publish action. Audit events store action, actor key ID, object ID and timestamp, without message bodies, keys or precise location. Analytics returns only aggregate counts for the current organisation. The dashboard has loading, empty, offline, error and permission-denied states tied to these actual API responses.

## Tests

```powershell
cd meshlink/services/api
python -m pip install -e '.[test]'
python -m pytest -q
python -m alembic upgrade head
cd ../../apps/dashboard
npm ci
npm test
npm run build
```

Tests use fictional data and SQLite. They do not verify PostGIS container startup, Android sync, cryptographic signatures, radio communication or organisation operations. Use `docs/setup/backend.md` and `docs/setup/dashboard.md` for the current verification result.
