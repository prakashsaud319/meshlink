# Privacy design — experimental build

Profile name, random local routing UUID, approved peer aliases, drafts and the most recent history view are local. Nearby advertises a fresh session alias, not the profile name, email, phone number or permanent identifier. Routing UUIDs are exchanged only inside an approved session. They are not a reviewed identity scheme.

Room stores up to 10,000 message rows in app-private unencrypted storage. The UI shows 200 recent rows. Android device encryption and sandbox apply, but app-level encrypted storage and retention management are unfinished. Expiration stops transfers; it does not erase history. Backups are disabled by manifest flags, with explicit Android 12+ cloud-backup/device-transfer exclusions. Device-specific backup behavior still requires evaluation. App uninstall clears local app data and changes the routing identity after reinstall.

No cloud endpoint, analytics SDK, location collection, relay or gateway is implemented. Google Play services operates the local transport and has its own behavior and policies. Internet permission allows its supported local transports; the app does not contain an upload service. Sessions require explicit start and visible app, stop when backgrounded, and are bounded to 15 minutes.

Do not log plaintext messages, precise locations or keys. No public deployment or external organisation testing is authorized. Full export/delete controls, permission UX review, metadata retention policy and independent privacy review are future gates.
