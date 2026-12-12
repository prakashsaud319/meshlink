# Research simulator

**SIMULATION — NOT LIVE NETWORK DATA.** The dependency-free Node simulator is independent of Android. It models direct, bounded-token replication and spray-and-wait policies using seeded discrete contacts or a bounded random walk. Contacts have duration and byte capacity. Nodes have storage limits, relay consent, hop/copy budgets, disconnection windows, durable restart events and optional explicitly enabled abstract gateway links. Payloads are IDs and byte counts, never real messages or cryptographic envelopes.

```powershell
# From meshlink:
npm test
npm run simulate -- simulator/scenarios/direct.json
npm run simulate -- simulator/scenarios/sequential-relay.json
```

Reports include JSON (scenario, metrics, event log, assumptions), CSV, Markdown and an SVG chart. Test scenarios cover direct delivery, four-node relay, carrier bridge, 25/100 devices, low relay participation, constrained storage, delayed receipt, expiration and gateway intermittence. Change `policy` to `direct`, `bounded` or `spray` to compare routing. Use the same seed and scenario when comparing policies.

Times are abstract ticks, not measured seconds. PeakStorageBytes sums per-node high-water marks, not simultaneous network-wide occupancy. Communication workload counts payload and receipt bytes and omits discovery/inventory overhead. Inventory suppresses duplicate payload bytes; duplicate-bytes remains zero in this model and is not a field measurement. A restart preserves modeled durable queues; no process/filesystem crash is emulated. Destination receipts describe a modeled event, not authenticated radio evidence. Initial source enqueue can fail under storage limits and remains part of generated denominator. No battery consumption estimate is produced. No encryption, physical propagation, real internet transport or emergency response is simulated.

Run deterministic tests before experiments. Reports are research artifacts only, not validation of the Android application.
