# Room schema v1

Initial implemented entity: Message (`messages`). Primary key: global random UUID; fields: peer routing UUID, body, incoming flag, state, creation/expiration/retry timestamps, attempts. Indexes: (peer, created), state, expires. Latest 200 records shown, maximum 10,000 stored. Expired outbound messages cease retrying; history retention controls are still pending. No plaintext keys are stored.

```mermaid
erDiagram
    LOCAL_PREFERENCES ||--o{ MESSAGE : "local identity (not SQL FK)"
    LOCAL_PREFERENCES {
        string identity "routing UUID, not cryptographic key"
        string name
        string language
        string draft
        string contact_aliases
    }
    MESSAGE {
        string id PK
        string peer
        string body
        string state
        boolean incoming
        long created
        long expires
        long retryAt
        int attempts
    }
```

Profile/contact aliases/draft/preferences currently use app-private SharedPreferences. M2 expansion must introduce proper Contact/Conversation/Identity/Receipt/Transfer records and SQL foreign keys. UI state derives from persisted messages, not fabricated network events. Room operations run on one serial executor, and insertion completion precedes receipt creation. No destructive migration fallback. Room schema JSON is generated on the first successful build and must be reviewed and committed. Fresh v1 has no version-to-version migration yet; migration testing becomes required before v2.
