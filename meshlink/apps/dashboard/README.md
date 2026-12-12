# Organisation dashboard

Optional Next.js/TypeScript/Tailwind dashboard backed by the local FastAPI service. The Android app does not require it. Views render API data only and provide explicit loading, empty, offline, error and permission-denied states. A bearer key is held in a short-lived HttpOnly SameSite cookie and proxied server-side; it is not stored in browser localStorage. The local Docker Compose binds the dashboard to 127.0.0.1. Do not expose this development server publicly.

After bootstrap through the API, sign in with the issued administrator key. Overview shows aggregate counts. Assistance, Resources, Announcements, Devices, Access and Audit call real organisation-scoped endpoints. New assistance requests are only **recorded**; new resources are **unverified**; announcements are drafts until an admin publishes them. All examples should use fictional information.

From this directory: `npm ci`, `npm test`, `npm run build`. For a local backend started separately, set `MESHLINK_API_URL=http://127.0.0.1:8000` and run `npm run dev`. Docker Compose configures the internal API URL automatically.
