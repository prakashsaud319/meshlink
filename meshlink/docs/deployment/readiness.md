# Deployment status

No public deployment, publication, external organisation contact or release signing performed. This repository is an experimental local development deliverable. The organisation dashboard, website and API are deferred; their directories contain scope notices only.

CI now runs in the private GitHub repository. Java compilation, debug APK assembly, 20 JVM tests and the Node checks ran in cloud CI. Lint remediation is tracked in draft PR #5. Action versions are pinned to release tags, not commit SHAs; harden before production. Secret scanning runs with read permissions and comments disabled. GitHub dependency review is unavailable for this private repository without the required GitHub security feature, so that job is explicitly limited to public repositories; it is not represented as a passed private-repository vulnerability review. No signing secrets are embedded; CI uses a disposable debug key only.

Production gates: physical direct/relay tests, cryptographic design/review, privacy review, encrypted storage, reproducible device benchmarks, verified translations/accessibility, signing/recovery procedures, dependency inventory, incident response, owner authorization for publication.
