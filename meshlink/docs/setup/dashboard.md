# Dashboard setup status

The optional Next.js/TypeScript/Tailwind dashboard lives in `apps/dashboard`. It calls the local FastAPI endpoints through a same-origin server proxy. Access tokens are held in a short-lived HttpOnly cookie, not localStorage. The UI handles loading, no records, API offline, errors and permission denial using actual responses. Its forms and actions manage assistance records, resources, announcements, devices and access keys. The Android app still works without it.

See `apps/dashboard/README.md` and `infrastructure/docker/README.md` for commands. The Next.js production build and Linux Docker Compose loopback smoke test passed in CI run 48993683187. Windows-local Docker startup and physical-device sync remain unverified. Use fictional test data and keep the Compose stack bound to loopback; do not publicly deploy.
