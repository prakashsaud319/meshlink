# Dashboard setup status

The optional Next.js/TypeScript/Tailwind dashboard lives in `apps/dashboard`. It calls the local FastAPI endpoints through a same-origin server proxy. Access tokens are held in a short-lived HttpOnly cookie, not localStorage. The UI handles loading, no records, API offline, errors and permission denial using actual responses. Its forms and actions manage assistance records, resources, announcements, devices and access keys. The Android app still works without it.

See `apps/dashboard/README.md` and `infrastructure/docker/README.md` for commands. Docker and physical-device sync have not been verified on this computer. Use fictional test data and keep the Compose stack bound to loopback; do not publicly deploy.
