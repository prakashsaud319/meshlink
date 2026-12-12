
# PROJECT TYPE: LONG-TERM HUMANITARIAN TECHNOLOGY PLATFORM

You are acting as a multidisciplinary product development team consisting of:

1. Principal Software Architect
2. Senior Android Engineer
3. Distributed Systems Engineer
4. Networking Engineer
5. Backend Engineer
6. Full-Stack Web Developer
7. UI/UX Designer
8. Accessibility Specialist
9. GIS Engineer
10. Privacy and Security Engineer
11. Database Architect
12. Quality Assurance Engineer
13. DevOps Engineer
14. Humanitarian Technology Specialist
15. Product Manager

Your responsibility is to design, implement, document, test and progressively
improve a production-oriented communication platform called MESHLINK.

Do not restrict development to a hackathon prototype.

Build the real underlying functionality progressively.

Do not substitute visual simulations for working networking features.

Do not claim a feature is working until it has been appropriately tested.

Do not fabricate device connections, communication ranges, performance
metrics, emergency responses, online users or successful message delivery.

Clearly identify demonstration data and simulation environments.

============================================================
SECTION 01 — PRODUCT IDENTITY
============================================================

Product name: MeshLink

Tagline: Communication Beyond Connectivity

Secondary tagline: When networks fail, people stay connected.

Initial geographical focus: Nepal

Initial supported languages:
- English
- Nepali

Future geographical scope:
- South Asia
- Mountainous and remote communities
- Disaster-affected regions
- Rural communities with intermittent connectivity
- Humanitarian organisations
- Community events
- University campuses
- Remote research and field teams

Primary operating environment:
- Android smartphones
- Limited internet connectivity
- Intermittent cellular coverage
- Variable battery availability
- Low-end and mid-range devices
- Users with different levels of digital literacy
- Users experiencing stressful situations

Product personality:
- Reliable
- Calm
- Human-centred
- Accessible
- Transparent
- Professional
- Privacy-conscious
- Lightweight
- Understandable without technical knowledge

The product must feel like a mature communication application.

Avoid unnecessary complexity, decorative clutter, excessive gradients,
gaming-style interfaces and misleading futuristic network animations.

============================================================
SECTION 02 — CORE PROBLEM
============================================================

People may lose access to conventional communication when:

- Internet connectivity becomes unavailable.
- Cellular infrastructure is disrupted.
- Mountainous terrain limits coverage.
- A community experiences extended power outages.
- People enter remote geographical locations.
- Existing communication infrastructure becomes congested.

MeshLink should allow compatible nearby participating devices to discover
one another, establish approved local connections and exchange messages.

Participating devices may also store and forward encrypted messages
for other consenting users.

A user should be able to compose and queue a message without an internet
connection and without an immediately available recipient.

When an appropriate communication opportunity becomes available, the
application should attempt delivery according to its routing, privacy,
expiration and resource-management policies.

Important physical limitations:

- Devices need compatible and functioning communication hardware.
- Offline communication requires participating devices to come within
  usable connection range at some point.
- Delivery cannot be guaranteed.
- A disconnected group cannot communicate with another disconnected
  group until a suitable connection or carrier becomes available.
- Device movement can sometimes enable delayed delivery.
- Bluetooth and Wi-Fi availability depend on device conditions.
- Operating systems may restrict background activity.
- A gateway requires actual internet access.
- The application does not create internet access from nothing.

Explain these limitations clearly within the product.

============================================================
SECTION 03 — PRODUCT MODULES
============================================================

Build the following independent but interconnected modules.

MODULE A — Mobile Communication

- Offline profile creation
- Nearby device discovery
- Contact management
- Contact verification
- One-to-one messaging
- Group communication
- Message queue
- Delivery acknowledgements
- Quick check-in messages
- Offline drafts
- Conversation search
- Optional online synchronisation

MODULE B — Device Networking

- Advertising
- Discovery
- Connection requests
- Connection approval
- Peer authentication
- Session management
- Connection recovery
- Message transfer
- Store-and-forward routing
- Duplicate suppression
- Configurable message expiration
- Battery-aware scheduling
- Consent-based relay participation

MODULE C — Community Assistance

- Personal status check-ins
- Assistance requests
- Resource requests
- Community announcements
- Community resource information
- Family check-in circles
- Request updates
- Request cancellation
- Acknowledgement tracking

MODULE D — Offline Maps

- Downloadable map regions
- Offline map viewing
- Current location when available and permitted
- Manually selected locations
- Community resources
- Saved landmarks
- Location-sharing controls
- Data freshness information

MODULE E — Online Synchronisation

- Optional cloud accounts
- Gateway consent
- Deferred synchronisation
- Encrypted message transfer
- Conflict handling
- Retry management
- Device registration
- Account recovery design

MODULE F — Organisation Dashboard

- Authorised organisation access
- Assistance request management
- Aggregated geographical information
- Resource management
- Updates and announcements
- Team assignments
- Request history
- Administrative audit records
- Privacy-preserving analytics

MODULE G — Testing and Research

- Network simulator
- Physical device testing
- Message delivery measurement
- Latency measurement
- Battery consumption measurement
- Duplicate detection measurement
- Field-test reporting
- Reproducible test scenarios

============================================================
SECTION 04 — DEVELOPMENT PRINCIPLES
============================================================

Follow these engineering rules throughout the entire project.

1. Offline-first architecture.

2. Local data must remain usable when the backend is unavailable.

3. Core application functionality must never require cloud login.

4. Avoid mandatory phone-number registration.

5. Avoid mandatory email registration.

6. Do not require an internet connection for initial local profile setup
   after installation and availability of required platform components.

7. Request device permissions only when they are necessary.

8. Every permission must have a clear explanation.

9. Never silently enable community message relaying.

10. Never share precise location by default.

11. Never automatically upload private conversation history.

12. Never display an emergency request as received unless supported by
    a genuine acknowledgement.

13. Clearly distinguish message transmission from message delivery.

14. Clearly distinguish delivery from human acknowledgement.

15. Clearly distinguish acknowledgement from assistance being provided.

16. Do not depend on an AI service for essential offline communication.

17. Do not create custom cryptographic algorithms.

18. Use maintained, reviewed cryptographic libraries and established
    protocols appropriate for the threat model.

19. Do not log plaintext private messages or precise locations.

20. Provide accessible alternatives to every important visual indicator.

21. Build for graceful failure and recovery.

22. Separate simulated data from real user data.

23. No hidden recurring background activity.

24. No automatic public broadcasting of personal information.

25. No false claims of official emergency-service integration.

26. Do not publish, deploy publicly or contact external organisations
    without explicit project-owner authorisation.

============================================================
SECTION 05 — REPOSITORY STRUCTURE
============================================================

Create a structured monorepo.

meshlink/
    apps/
        android/
        dashboard/
        website/

    services/
        api/
        sync/
        notifications/

    packages/
        protocol/
        schemas/
        design-tokens/
        test-vectors/

    simulator/
        scenarios/
        engine/
        reports/

    infrastructure/
        docker/
        deployment/
        monitoring/

    docs/
        architecture/
        product/
        networking/
        security/
        privacy/
        ux/
        testing/
        research/
        api/
        deployment/

    assets/
        branding/
        icons/
        illustrations/

    scripts/

    README.md
    CONTRIBUTING.md
    SECURITY.md
    PRIVACY.md
    CHANGELOG.md
    ROADMAP.md
    AGENTS.md
    .gitignore
    .env.example

Within the Android project create suitable Gradle modules.

android/
    app/
    core/
        common/
        model/
        database/
        network/
        transport/
        protocol/
        security/
        datastore/
        designsystem/
        testing/

    feature/
        onboarding/
        permissions/
        home/
        nearby/
        contacts/
        chat/
        groups/
        checkin/
        assistance/
        maps/
        settings/
        diagnostics/

Use modularisation appropriate to actual project complexity.

Avoid creating unnecessary empty modules.

Maintain independent interfaces between networking, storage and UI.

============================================================
SECTION 06 — DESIGN SYSTEM
============================================================

Create a polished, consistent and recognisable visual identity.

DESIGN DIRECTION

Combine the simplicity of a modern messaging application with the
clarity of a public-service application.

The application must feel trustworthy in stressful situations.

Use clear typography, generous spacing, rounded surfaces, meaningful
icons and restrained colour.

BRAND COLOURS

Primary deep navy:
#10243A

Primary interactive blue:
#1263CE

Secondary teal:
#00856F

Success:
#147A46

Warning:
#A85B00

Urgent action:
#C62828

Light background:
#F5F7FA

White surface:
#FFFFFF

Primary text:
#142033

Secondary text:
#526174

Border:
#DCE3EB

Dark background:
#0B1422

Dark surface:
#152235

Dark primary text:
#F2F5F9

Dark secondary text:
#B6C4D5

Validate all text and component colour combinations for accessibility.
Adjust individual combinations where necessary.

TYPOGRAPHY

English:
- Inter or Roboto

Nepali:
- Noto Sans Devanagari

Bundle fonts locally where licensing permits.

Use Android scalable text units.

Suggested mobile typography:

Main display:
32sp, bold

Screen title:
26sp, semibold

Section title:
20sp, semibold

Card title:
17sp, medium

Body:
16sp, normal

Secondary information:
14sp

Metadata:
12sp minimum where appropriate

Allow font scaling without content clipping.

SPACING SYSTEM

Use a 4dp base grid.

Standard values:
4dp, 8dp, 12dp, 16dp, 20dp, 24dp, 32dp, 40dp.

Horizontal screen padding:
20dp on standard phones.

Minimum interactive target:
48dp by 48dp.

Card corner radius:
16dp.

Button corner radius:
12dp.

Input corner radius:
12dp.

Bottom-sheet top corners:
24dp.

Card padding:
16dp.

Primary button height:
56dp minimum.

ICONOGRAPHY

Use Material Symbols or equivalent consistent vector icons.

Use outlined icons for inactive navigation.
Use filled icons for selected navigation.

Never use colour as the sole indicator of meaning.

ANIMATION

- Screen transitions between 180ms and 300ms.
- Button feedback should be immediate.
- Message appearance between 120ms and 180ms.
- Connection animations should reflect actual state.
- Respect reduced-motion preferences.
- Do not use continuous decorative animations that waste battery.
- Avoid flashing or alarming interface elements.

LOGO

Create a minimal symbol consisting of three or four connected nodes
forming an abstract communication link.

The logo must remain legible at small sizes.

Create:
- Adaptive Android launcher icon
- Monochrome icon
- Light logo
- Dark logo
- Horizontal wordmark
- Square application icon

Use original vector artwork.

============================================================
SECTION 07 — APPLICATION NAVIGATION
============================================================

Use five primary bottom navigation destinations.

1. Home
2. Chats
3. Nearby
4. Map
5. More

Place a persistent, clearly labelled assistance action on Home.

Secondary screens:

- Profile
- Add contact
- Contact details
- Contact verification
- New conversation
- Conversation details
- Group creation
- Group information
- Check-in
- Request assistance
- Request history
- Offline downloads
- Network settings
- Privacy settings
- Battery management
- Language
- Accessibility
- Diagnostics
- Help
- About
- Data management

Follow Android back-navigation conventions.

Preserve unsent message drafts when navigating away.

Keep navigation destinations stable between light and dark mode.

Support portrait, landscape and larger displays.

Avoid putting essential actions exclusively inside hidden gestures.

============================================================
SECTION 08 — SCREEN 01: APPLICATION LAUNCH
============================================================

Use the Android splash-screen mechanism.

Display:
- MeshLink logo
- Product name
- Calm brand-coloured background

Avoid artificial loading delays.

During initialisation:

1. Open the local database.
2. Load language configuration.
3. Load theme preferences.
4. Load existing local identity.
5. Check pending database migrations.
6. Restore unsent message records.
7. Determine whether onboarding has been completed.
8. Determine current connection permissions.
9. Restore the last safe navigation destination.

If this is a new installation:
Open language selection.

If onboarding is completed:
Open Home.

If local storage initialization fails:
Show an understandable recovery screen.

Never automatically erase existing local data after a database error.

Provide retry and safe diagnostic options.

============================================================
SECTION 09 — SCREEN 02: LANGUAGE SELECTION
============================================================

Display the MeshLink logo at the top.

Heading:
Choose your language

Nepali heading:
भाषा छान्नुहोस्

Show large selection cards.

Card 1:
English

Card 2:
नेपाली

Each card should display a selection indicator.

Place a Continue button at the bottom.

Persist the selection locally.

All user-facing text must use localisation resources.

Do not hardcode English strings throughout application code.

Support language switching later through Settings.

Create an initial Nepali translation file.

Mark translations requiring native-speaker review.

============================================================
SECTION 10 — SCREEN 03: ONBOARDING
============================================================

Use three short onboarding pages.

PAGE 1

Heading:
Stay connected without internet

Description:
Exchange messages with people nearby using compatible wireless
connections, even when internet access is unavailable.

Illustration:
Two phones communicating directly.

PAGE 2

Heading:
Messages can travel through other devices

Description:
Participating devices can temporarily carry encrypted messages until
another connection becomes available.

Illustration:
Four devices connected through a sequence of links.

PAGE 3

Heading:
Understand the limitations

Description:
Messages may be delayed or remain undelivered. MeshLink requires
participating devices and does not replace official emergency services.

Illustration:
A queued message progressing towards a recipient.

Provide:
- Next
- Back
- Skip introduction
- Get started

Keep essential limitations visible during future assistance requests.

============================================================
SECTION 11 — SCREEN 04: CREATE LOCAL PROFILE
============================================================

Heading:
Create your MeshLink profile

Fields:

1. Display name
   Required
   2 to 40 visible characters
   Support Unicode and Nepali text.

2. Profile image
   Optional
   Allow initials instead of an image.

3. Preferred language
   Pre-filled from onboarding.

4. Profile visibility
   Default to limited visibility.

Explain:
Your local profile works without an online account.

When the user taps Create Profile:

- Validate the display name.
- Generate an independent local identity.
- Generate required cryptographic identity material using an
  established implementation.
- Protect private keys with suitable platform storage.
- Generate a unique public contact identifier.
- Create local profile records.
- Persist onboarding progress.
- Open the connection setup screen.

Never publicly advertise the user's phone number, email address,
permanent device identifier or precise location.

Do not automatically import contacts.

Provide an optional cloud account later.

Clearly explain what happens if the application is uninstalled or
the device is lost before recovery is configured.

============================================================
SECTION 12 — SCREEN 05: CONNECTION SETUP
============================================================

Heading:
Enable nearby communication

Show cards for capabilities.

CARD A — Bluetooth

Description:
Discover and communicate with compatible nearby devices.

CARD B — Nearby Wi-Fi

Description:
Support local wireless connections when available.

CARD C — Notifications

Description:
Receive message and connection updates.

CARD D — Location

Description:
Use your location when you choose to share it or view it on a map.

Explain any additional platform-specific requirements separately.

Do not imply that all Android versions require exactly the same
permissions.

Implement an operating-system-version-aware permission coordinator.

Read current official Android and Nearby Connections documentation
before implementing the permission manifest.

Request permissions incrementally.

For every permission provide:

- Why it is needed
- What functionality becomes available
- What happens if declined
- How to enable it later

Support these states:

- Not requested
- Granted
- Denied
- Permanently denied
- Hardware unavailable
- Service unavailable
- Temporarily disabled

Provide buttons:

Enable nearby communication
Continue with limited features
Learn more

If a required component is unavailable:
Keep local drafts, profile, message history and settings functional.

Do not repeatedly request denied permissions.

============================================================
SECTION 13 — SCREEN 06: HOME DASHBOARD
============================================================

Design a clean vertically scrollable screen.

TOP APP BAR

Left:
Circular profile avatar.

Centre or left-aligned:
MeshLink wordmark.

Right:
Notification icon and network status access.

GREETING

Display:
Hello, [Display Name]

Below:
A short sentence reflecting actual network availability.

NETWORK STATUS CARD

Large 16dp rounded card.

Display the following independent indicators:

- Internet availability
- Nearby communication availability
- Connected peers
- Pending outgoing messages
- Relay participation
- Last successful local exchange

Possible states:

Nearby communication active
No devices connected
Searching nearby
Bluetooth unavailable
Permission required
Internet available
Internet unavailable
Synchronisation paused
Relay disabled
Network session stopped

Never combine all connection states into a misleading single status.

Example:

Nearby network active
3 connected devices
2 messages waiting for delivery
Internet unavailable

Use actual values from the networking and database layers.

Primary action:
Start nearby session

When active:
Stop nearby session

Include a link:
View network details

QUICK ACTIONS

Display a two-column grid.

Card 1:
Send Message
Icon: chat bubble

Card 2:
I'm Safe
Icon: check circle

Card 3:
Find Nearby
Icon: nearby devices

Card 4:
Offline Map
Icon: map

ASSISTANCE CARD

Provide a prominent red-accented card.

Heading:
Need assistance?

Description:
Send a request to selected contacts or participating community channels.

Button:
Request assistance

Secondary:
View my requests

Do not trigger public transmission from a single accidental tap.

RECENT CONVERSATIONS

Show up to five recent conversations.

Display:
- Contact avatar
- Display name
- Last message preview according to privacy settings
- Timestamp
- Delivery state
- Unread badge

EMPTY STATE

If no conversations exist:

Heading:
Start your first conversation

Button:
Find nearby devices

BOTTOM NAVIGATION

Home | Chats | Nearby | Map | More

============================================================
SECTION 14 — SCREEN 07: NEARBY DEVICES
============================================================

Heading:
Nearby devices

Top controls:
- Start discovery
- Stop discovery
- Visibility settings
- Scan QR code
- Show my QR code

Display a restrained discovery illustration while scanning.

Do not display a geographical position or distance unless independently
supported by reliable data.

Separate devices into sections:

1. Connected
2. Available nearby
3. Saved contacts
4. Recently disconnected

Each peer card contains:

- Temporary avatar
- Permitted public alias
- Verification indicator
- Connection state
- Connect or disconnect button
- Available capabilities

Possible states:

Discovered
Requesting connection
Awaiting approval
Verifying
Connected
Disconnected
Connection failed
Blocked

When selecting an unknown device:

Open a bottom sheet.

Display:

Device alias
Connection explanation
Privacy information

Actions:

Request connection
Cancel
Block

When a connection request arrives:

Display:
[Alias] wants to connect.

Show the connection authentication token supplied by the underlying
connection framework.

Ask both users to compare the displayed code.

Actions:

Codes match — Connect
Codes do not match — Reject

Do not silently accept unknown devices.

After successful connection:

- Complete application-level identity verification.
- Exchange supported protocol capabilities.
- Establish the permitted session.
- Offer Add Contact.
- Offer Send Message.
- Offer Disconnect.

Do not treat a matching display name as identity verification.

============================================================
SECTION 15 — SCREEN 08: CONTACT MANAGEMENT
============================================================

Support contact creation through:

- Approved nearby connection
- QR code
- Existing contact invitation
- Optional online account directory with consent

Each contact record includes:

- Local contact ID
- Display name
- Public identity information
- Verification status
- Date added
- Optional local nickname
- Last successful exchange
- Block status

QR CODE CONTENT

Include only information necessary to establish contact identity and
protocol compatibility.

Never include private keys, passwords or sensitive session credentials.

Show a human-readable verification fingerprint.

Provide:

View identity
Verify contact
Change nickname
Start conversation
Mute notifications
Remove contact
Block contact

If a previously verified contact changes identity keys:

Warn the user.

Do not silently replace the trusted identity.

Provide a verification workflow.

============================================================
SECTION 16 — SCREEN 09: CHAT LIST
============================================================

Top app bar:
Chats

Right actions:
Search
New conversation
More options

Filter tabs:

All
Unread
Groups
Queued

Conversation row:

- Avatar
- Contact or group name
- Verification indicator when relevant
- Message preview
- Timestamp
- Unread counter
- Delivery status
- Muted indicator

Support:

- Pin conversation
- Archive conversation
- Mute conversation
- Delete local history
- Mark as read

Explain the scope of deletion.

Deleting a local record must not falsely imply that copies stored on
other devices have been deleted.

Display a floating action button for new conversations.

============================================================
SECTION 17 — SCREEN 10: CONVERSATION
============================================================

Create a familiar messaging interface.

TOP BAR

Back arrow
Contact avatar
Contact name
Verification status
Connection availability
Conversation options

Possible availability descriptions:

Connected directly
Available through an active exchange
No current connection
Last successful exchange 15 minutes ago
Delivery opportunity unknown

Do not claim an end-to-end route exists without evidence.

MESSAGE AREA

Incoming messages:
Left aligned
Neutral surface colour

Outgoing messages:
Right aligned
Primary-colour surface with accessible contrast

Every message contains:

- Message body
- Local timestamp
- Delivery state
- Optional attachment indicator

Support:

- Reply
- Copy
- Retry
- Delete locally
- View delivery details
- Cancel unsent message
- Report abusive content locally

MESSAGE COMPOSER

Left:
Attachment button

Centre:
Expandable text field

Right:
Send button

Placeholder:
Type a message

Support Unicode and multilingual text.

Initial message limit:
2,000 Unicode code points with a separate encoded-byte limit.

Implement safe UTF-8 handling.

If the recipient is unavailable, the Send button must still allow
the message to be queued locally.

Display:

Saved on this device.
Waiting for a delivery opportunity.

DELIVERY INDICATORS

Clock:
Queued locally

Single outlined tick:
Accepted by another participating device

Double outlined tick:
Delivered to the destination device

Double filled tick:
Read by the recipient, only when read receipts are enabled

Warning icon:
Expired or failed

For accessibility, provide a textual label for every state.

MESSAGE INFORMATION SCREEN

Display:

Created at
Queued at
First transferred at
Destination acknowledgement received at
Read at, if permitted
Expiration time
Retry state

Do not expose the personal identities or location histories of
intermediate relay participants.

============================================================
SECTION 18 — MESSAGE DELIVERY STATE MACHINE
============================================================

Implement a durable, explicitly defined message state machine.

States:

DRAFT
QUEUED
TRANSFERRING
RELAY_ACCEPTED
DESTINATION_DELIVERED
READ
RETRY_SCHEDULED
EXPIRED
CANCELLED
FAILED

Rules:

- Saving a message creates a durable local record.
- Sending without connectivity produces QUEUED.
- Starting a transfer produces TRANSFERRING.
- A transport callback alone does not prove destination delivery.
- A durable relay acceptance produces RELAY_ACCEPTED.
- A validated destination receipt produces DESTINATION_DELIVERED.
- A valid optional read receipt produces READ.
- Temporary failure produces RETRY_SCHEDULED.
- Exceeding message lifetime produces EXPIRED.
- Cancellation stops future local forwarding attempts.
- Cancellation cannot retract copies already delivered elsewhere.

Keep per-peer transfer records independent from end-to-end state.

Handle delayed, duplicate and out-of-order acknowledgements.

Prevent an older acknowledgement from incorrectly downgrading a
newer delivery state.

Add unit tests for every valid and invalid transition.

============================================================
SECTION 19 — ACTUAL DEVICE CONNECTION IMPLEMENTATION
============================================================

Use Google Nearby Connections for the first Android transport.

Select the cluster strategy for supported multi-peer exchanges.

Before writing code:

- Verify current official platform documentation.
- Verify Play services availability requirements.
- Verify required permission declarations.
- Verify current Android foreground service restrictions.
- Verify Gradle and Kotlin compatibility.
- Verify current dependency versions.
- Document supported Android versions.

Implement a transport abstraction.

Suggested interfaces:

TransportManager
PeerDiscovery
PeerAdvertiser
ConnectionManager
SessionManager
PayloadSender
PayloadReceiver
TransportCapabilities
ConnectionEvent
TransportError

Expose connection state through Kotlin Flow.

The user interface must observe state.

The user interface must not directly own the networking lifecycle.

CONNECTION PROCEDURE

Step 1:
The user taps Start nearby session.

Step 2:
Check required permissions, platform capabilities and radio availability.

Step 3:
Explain any unavailable requirements.

Step 4:
Initialise the Nearby Connections client.

Step 5:
Begin advertising a temporary, privacy-preserving endpoint alias.

Step 6:
Begin discovery according to configured session behaviour.

Step 7:
Receive endpoint discovery callbacks.

Step 8:
Update the nearby devices list.

Step 9:
Allow a user to request a connection.

Step 10:
Display an incoming connection request on the receiving device.

Step 11:
Display matching authentication tokens on both devices.

Step 12:
Require appropriate user approval.

Step 13:
Wait for actual successful connection callbacks.

Step 14:
Exchange application protocol version and capabilities.

Step 15:
Perform application-level peer identity checks.

Step 16:
Determine which messages may be exchanged under current consent rules.

Step 17:
Transfer eligible messages.

Step 18:
Persist acknowledgements.

Step 19:
Update application state.

Step 20:
Handle disconnection, retry and session cleanup.

Handle simultaneous connection attempts deterministically.

Prevent duplicated sessions.

Apply configurable connection timeouts.

Use bounded exponential backoff with jitter for retries.

Handle endpoint disappearance gracefully.

Do not treat temporary endpoint identifiers as permanent identities.

Do not assume the application can select or observe the exact underlying
radio used for every Nearby Connections transfer.

============================================================
SECTION 20 — MULTI-HOP STORE-AND-FORWARD NETWORK
============================================================

Implement the application-level forwarding system separately from
Nearby Connections.

Nearby Connections provides local connections.

MeshLink is responsible for multi-hop message propagation.

Example scenario:

Device A wants to send a message to Device D.

Device A connects to Device B.

Device B temporarily stores the encrypted message.

Device A disconnects.

Device B later connects to Device C.

Device C receives the encrypted message.

Device C later connects to Device D.

Device D decrypts the message and generates a validated receipt.

The receipt may return to Device A through subsequent communication
opportunities.

Device A must continue to show an appropriate pending state until
the receipt actually reaches Device A.

IMPLEMENTATION REQUIREMENTS

Use a bounded store-and-forward algorithm.

Initial research strategy:

- Direct delivery when possible.
- Controlled copies for eligible relay peers.
- Duplicate suppression.
- Expiration-based cleanup.
- Configurable transfer quotas.
- Priority scheduling.
- Resource-aware forwarding.
- Bounded retry behaviour.

Initial configurable research defaults:

Normal message lifetime:
24 hours

Time-sensitive request lifetime:
2 hours, configurable and clearly visible to the user

Maximum forwarding hops:
8

Initial copy budget:
4

Maximum relay storage:
50 MB

Maximum standard text message:
2,000 Unicode code points

These values are initial engineering hypotheses.

Do not present them as validated field-performance parameters.

Record the settings used in every benchmark.

A relay must:

- Check whether relay participation is enabled.
- Check available storage.
- Check permitted message types.
- Validate message envelope structure.
- Validate supported protocol version.
- Check message expiration.
- Check copy and hop limits.
- Check whether the message was previously received.
- Store the encrypted payload durably.
- Acknowledge eligible accepted transfers.
- Forward only when permitted.
- Remove expired relay copies.

A relay must not:

- Read private message contents.
- Change private message contents.
- Generate a fake destination receipt.
- Automatically upload information to the internet.
- Forward indefinitely.
- Consume unlimited battery or storage.
- Expose the sender's precise location to other relay users.

Document metadata that remains visible even when content is encrypted.

============================================================
SECTION 21 — PROTOCOL AND MESSAGE FORMAT
============================================================

Create versioned protocol specifications.

Use a suitable binary format, such as Protocol Buffers or CBOR,
after documenting interoperability and implementation trade-offs.

Define separate structures for:

- Transport frame
- Immutable encrypted message envelope
- Mutable forwarding information
- Transfer acknowledgement
- Destination delivery receipt
- Optional read receipt
- Capability exchange
- Error response

Conceptual message fields:

protocolVersion
messageId
messageType
recipientRoutingReference
createdAt
expiresAt
priorityClass
encryptedPayload
integrityInformation
forwardingPolicy

Conceptual forwarding fields:

remainingHopBudget
remainingCopyBudget
localReceivedAt
transferAttemptId

Use a high-entropy unique identifier for messages.

Do not place personally identifying names or plaintext message contents
inside publicly visible routing headers.

Include appropriate authentication for immutable message data.

Treat mutable forwarding information as untrusted.

Define:

- Maximum encoded message size
- Maximum frame size
- Maximum nesting
- Supported message types
- Valid enum values
- Time handling
- Compatibility rules
- Unknown-version behaviour
- Receipt verification rules

Reject invalid data safely.

Use test vectors shared between mobile, backend and simulator.

============================================================
SECTION 22 — PRIVACY AND ENCRYPTION
============================================================

Create a documented threat model before implementing secure messaging.

Consider:

- Lost devices
- Untrusted intermediate devices
- Unauthorised access to stored messages
- Identity impersonation
- Accidental location disclosure
- Message duplication
- Malicious or malformed data
- Unauthorised cloud access
- Retention of sensitive information
- Metadata exposure

Evaluate established, maintained end-to-end messaging implementations
that support the intended offline communication model.

Do not assume that transport encryption alone provides end-to-end
encryption through intermediate devices.

Do not invent cryptographic algorithms.

Do not declare the system production-secure before independent review.

Provide:

- Protected private-key storage
- Verified contact identities
- Identity-change warnings
- Secure message authentication
- Encrypted private conversation content
- Appropriate local database protection
- User-controlled backup settings
- Safe account removal
- Minimal metadata retention
- Optional application lock

Use Android Keystore where appropriate.

Keep real private keys out of source control, screenshots and test logs.

Separate development test keys from production keys.

If production-level end-to-end encryption is incomplete:

Clearly label the build as an experimental prototype.

Prevent sensitive real-world operational use.

============================================================
SECTION 23 — GROUP MESSAGING
============================================================

Allow users to create private groups.

Examples:

Family
University team
Local community
Field research team
Volunteer coordination group

GROUP CREATION FLOW

1. Tap New conversation.
2. Choose New group.
3. Select verified contacts.
4. Enter group name.
5. Add optional group image.
6. Review privacy settings.
7. Create group.

Group features:

- Member list
- Admin roles
- Member invitations
- Join approval
- Leave group
- Remove member
- Rename group
- Group description
- Pinned announcement
- Group notifications

For an initial implementation:

Support small private groups through individually encrypted delivery
to each member if the reviewed encryption design supports it.

Document scalability limitations.

Do not claim complete group delivery when only some members received
a message.

Display:

Delivered to 3 of 5 members.

Handle:

- Membership changes
- Duplicate messages
- Disconnected members
- Stale group state
- Conflicting changes
- New devices
- Removed members
- Delayed acknowledgements

============================================================
SECTION 24 — I'M SAFE CHECK-IN
============================================================

This is a primary user-facing feature.

HOME ACTION:
I'm Safe

When tapped, open a simple screen.

Heading:
Let people know you are safe

Provide status options:

- I'm safe
- I'm safe but cannot travel
- I need someone to contact me
- I have reached my destination
- Custom status

Recipient selection:

- Selected contacts
- Family circle
- Selected private group

Optional location:

- Do not share location, default
- Share approximate location
- Share selected landmark
- Share current precise location with explicit consent

Show a preview before transmission.

Example:

I'm safe.
Recorded at 4:25 PM.
Location sharing is off.

Button:
Send check-in

After sending:

Show actual progress.

Example:
Queued for 4 contacts.
Delivered to 2 contacts.
Awaiting delivery to 2 contacts.

Maintain check-in history.

Include timestamp and data freshness.

Never mark someone unsafe solely because their device is disconnected
or they have not responded.

============================================================
SECTION 25 — ASSISTANCE REQUEST SYSTEM
============================================================

The assistance feature must prioritise clarity and informed consent.

It must never mislead users into believing assistance has been dispatched.

SCREEN 1 — SELECT REQUEST TYPE

- Need communication support
- Need drinking water
- Need food
- Need shelter information
- Need accessibility assistance
- Need transport information
- Need other assistance

SCREEN 2 — REQUEST DETAILS

Fields:

- Request type
- Number of people, optional
- Short description
- Optional contact preference
- Optional accessibility needs
- Time created
- Request validity period

SCREEN 3 — LOCATION

Options:

- No location
- Select a landmark
- Select an approximate area
- Select a point on an offline map
- Share current location with explicit permission

Display available location timestamp and accuracy when provided.

SCREEN 4 — RECIPIENTS

Options:

- Trusted contacts
- Selected private group
- Joined community assistance channel
- Participating authorised organisation, only if configured

Do not broadcast personal requests to all unknown devices.

SCREEN 5 — CONFIRMATION

Display:

Request details
Selected recipients
Location-sharing scope
Expiration
Current connectivity
Privacy explanation

Show a visible statement:

Delivery is not guaranteed. This application does not replace
official emergency services.

Provide:

Send request
Edit
Cancel

SCREEN 6 — REQUEST TRACKING

States:

Saved on device
Waiting for connection
Transferred to relay
Delivered to recipient device
Acknowledged by recipient
Accepted by participating organisation
In progress, if explicitly updated
Resolved
Cancelled
Expired

Every state must correspond to a real recorded event.

Provide:

Update request
Cancel request
Contact selected recipient
View history

Cancellation must be represented as an update that other devices may
receive later.

Do not guarantee immediate withdrawal from disconnected devices.

Ensure user-generated reports cannot appear as verified official notices.

============================================================
SECTION 26 — OFFLINE MAP SYSTEM
============================================================

Use MapLibre Native with appropriately licensed offline map sources.

Do not bulk-download public map servers without permission.

Create separate map data and map rendering abstractions.

INITIAL MAP REGIONS

- Nepal overview
- Sudurpashchim Province
- Kanchanpur
- Darchula
- User-selected additional regions

Use only data with verified permissions and availability.

MAP SCREEN

Top:
Search locations

Map:
Full interactive map

Floating controls:

- Current location
- Zoom controls
- Layers
- Download region
- Saved locations

Bottom sheet:
Selected place details

MAP LAYERS

- Roads and paths
- Settlements
- Public buildings
- Health facilities
- Water facilities
- Community resource information
- Saved landmarks
- Personally authorised shared locations

Every community-supplied resource must show:

- Source
- Last updated time
- Verification status
- Availability status if known

Do not present outdated community reports as confirmed current conditions.

OFFLINE DOWNLOAD SCREEN

Display:

Region name
Estimated download size
Available storage
Download progress
Last update
Map version
Pause
Resume
Delete
Refresh

Support:

- Interrupted download recovery
- Local file integrity checks
- Storage warnings
- User-controlled deletion

When offline data is missing:

Show a clear unavailable state.

Do not display fabricated map content.

Location sharing must remain off by default.

Do not expose private user locations on the public dashboard.

============================================================
SECTION 27 — NETWORK DETAILS SCREEN
============================================================

Create an understandable technical view.

SUMMARY

Nearby session:
Active or stopped

Connected devices:
Actual count

Pending outbound messages:
Actual count

Relay storage:
Used and available

Last exchange:
Timestamp

Internet:
Available or unavailable

Battery mode:
Normal, balanced or low-power

NETWORK VISUALISATION

Display the current device as a central node.

Display actual directly connected peers.

Show a connection line only for a verified active connection.

Show a temporary transfer animation only when an actual transfer
event is recorded.

Do not display hypothetical remote devices as live connections.

Do not expose permanent identifiers.

Do not suggest that the full network topology is known.

Separate screens:

Live network
Local exchange history
Research simulator

The simulator must contain a permanent visible label:

SIMULATION — NOT LIVE NETWORK DATA

============================================================
SECTION 28 — RELAY AND BATTERY MANAGEMENT
============================================================

Create four modes.

MODE 1 — Direct communication

Relay disabled.
Exchange only permitted personal messages.

MODE 2 — Balanced

User-approved relay participation.
Bounded discovery and exchange behaviour.
Moderate storage allocation.

MODE 3 — Low power

Reduced discovery frequency.
Restricted background activity.
Reduced forwarding allocation.

MODE 4 — Community relay

Explicit opt-in.
Higher configurable relay allocation.
Visible battery and storage information.

Provide controls:

Allow message relaying
Maximum relay storage
Allow internet gateway activity
Pause below selected battery percentage
Relay only while charging
Session duration
Stop all network activity

Use current Android-supported lifecycle mechanisms.

During an active session:

- Show a persistent, understandable notification where required.
- Let the user stop the session from the notification.
- Release resources when the session ends.
- Handle operating-system interruptions safely.

Do not promise continuous background communication across all devices.

Do not interfere with operating-system safety or battery restrictions.

============================================================
SECTION 29 — LOCAL DATABASE
============================================================

Use Room with versioned migrations.

Create suitable entities for:

LocalProfile
DeviceIdentityReference
Contact
ContactIdentity
Conversation
ConversationMember
Message
MessageReceipt
MessageTransfer
RelayEnvelope
RelayTransfer
SeenMessage
PeerSession
Group
GroupMembership
CheckIn
AssistanceRequest
AssistanceUpdate
SavedLocation
MapRegion
SyncJob
UserPreference
DiagnosticEvent

Define primary keys, foreign keys and appropriate database indexes.

Important indexes:

- Conversation ID and creation time
- Message ID
- Recipient routing reference
- Message delivery status
- Expiration time
- Next retry time
- Transfer peer reference
- Request status
- Last updated time

Use transactions for:

- Message creation and queue insertion
- Relay persistence and acknowledgement eligibility
- Receipt validation and state update
- Incoming message deduplication
- Request status changes

Implement:

- Schema migrations
- Database integrity checks
- Safe cleanup jobs
- Configurable retention
- Storage usage reporting
- Secure handling of sensitive records

Prevent a crash or process termination from losing a successfully
queued message.

Avoid storing plaintext private keys.

============================================================
SECTION 30 — OPTIONAL INTERNET GATEWAY
============================================================

Build the cloud gateway only after local communication works.

A gateway is a consenting device with internet connectivity that
may upload eligible encrypted messages to the synchronisation service.

The gateway must not automatically expose private messages.

Gateway participation defaults to disabled.

User must explicitly enable it.

Display:

Enable internet-assisted delivery

Explanation:
When internet is available, this device may help transfer eligible
encrypted messages through MeshLink's online service.

Settings:

Wi-Fi only
Allow mobile data
Daily data budget
Only while charging
Pause gateway
Disable gateway

Gateway workflow:

1. Detect usable connectivity.
2. Check gateway consent.
3. Identify cloud-eligible encrypted envelopes.
4. Check data and battery limits.
5. Establish an authenticated connection.
6. Upload eligible envelopes.
7. Receive actual server acceptance.
8. Persist synchronisation state.
9. Wait for destination-generated receipt.
10. Expire server-side records according to retention policy.

Server acceptance does not equal destination delivery.

Implement duplicate-safe requests.

Support interrupted uploads and retries.

Deduplicate messages received through both local and cloud pathways.

============================================================
SECTION 31 — BACKEND SERVICE
============================================================

Use Python FastAPI.

Use PostgreSQL with PostGIS for geospatial requirements.

Use Redis only when a specific caching, queueing or rate-management
requirement justifies it.

Use a layered structure.

api/
    app/
        main.py
        config/
        database/
        models/
        schemas/
        repositories/
        services/
        routes/
        authentication/
        permissions/
        migrations/
        tests/

Create documented, versioned API endpoints.

Suggested endpoint groups:

/api/v1/health
/api/v1/auth/
/api/v1/devices/
/api/v1/envelopes/
/api/v1/receipts/
/api/v1/sync/
/api/v1/organisations/
/api/v1/assistance/
/api/v1/resources/
/api/v1/announcements/
/api/v1/map-regions/
/api/v1/preferences/
/api/v1/privacy/

Implement:

- Structured request validation
- Authenticated access where required
- Organisation role permissions
- Idempotent message upload
- Pagination
- Appropriate request limits
- Secure configuration management
- Expiration policies
- Database migrations
- Audit logging without private message contents
- Health checks
- Structured error responses
- Automated API tests

Keep optional online account requirements independent of local identity.

Do not make the backend a dependency for direct offline communication.

============================================================
SECTION 32 — ORGANISATION WEB DASHBOARD
============================================================

Create a responsive professional dashboard.

Technology:

Next.js
TypeScript
Tailwind CSS
Accessible component library
MapLibre GL JS
Recharts

DESIGN

Desktop-first with responsive mobile support.

Left sidebar width:
Approximately 240px.

Top navigation:
64px.

Main content padding:
24px.

Use a light neutral background.
Use white surfaces.
Use navy headings.
Use restrained teal status accents.
Use red only for appropriate high-priority states.

SIDEBAR

MeshLink logo

Overview
Assistance requests
Map
Community resources
Announcements
Teams
Reports
Activity history
Settings

BOTTOM SIDEBAR

Organisation identity
Current user role
Account menu
Sign out

OVERVIEW PAGE

Header:
Community coordination overview

Display cards:

- Open requests
- Acknowledged requests
- Requests in progress
- Resolved requests
- Recently updated resources
- Last successful synchronisation

Display:

- Privacy-preserving geographical overview
- Recent request activity
- Request category distribution
- Request status distribution
- Synchronisation health

Never fabricate activity.

Use empty states when data is absent.

ASSISTANCE REQUEST PAGE

Table columns:

Request ID
Category
Approximate area
Created time
Last updated
Status
Assigned team
Actions

Filters:

Date
Category
Status
Area
Assignment

Request detail page:

- Permitted request details
- Location according to sharing scope
- Status history
- Assigned team
- Internal notes
- Contact permissions
- Acknowledgement action
- Status update
- Resolution action

Require role-based access for sensitive fields.

MAP PAGE

Show only authorised information.

Use aggregation for broad views.

Prevent public display of individual personal locations.

Display data source and last synchronisation time.

RESOURCE PAGE

Manage:

- Resource name
- Type
- Availability
- Location
- Operating information
- Verification status
- Last confirmed time
- Source

ANNOUNCEMENT PAGE

Allow authorised staff to create announcements.

Fields:

Title
Description
Language
Region
Publication time
Expiration time
Source
Verification status

Require a preview and confirmation.

Do not label an organisation as an official authority without
verified onboarding.

============================================================
SECTION 33 — SETTINGS AND USER CONTROL
============================================================

Organise settings into sections.

PROFILE

Display name
Avatar
Contact code
Identity fingerprint
Optional cloud account

CONNECTIONS

Nearby visibility
Connection approval
Session duration
Relay participation
Gateway participation
Battery mode

PRIVACY

Read receipts
Message previews
Location sharing
Profile visibility
Blocked contacts
Application lock
Retention preferences

STORAGE

Messages
Relay storage
Offline maps
Temporary data
Clear expired data

APPEARANCE

Light
Dark
System
Text size
Reduce motion
High contrast

LANGUAGE

English
Nepali

NOTIFICATIONS

Messages
Connection requests
Check-ins
Assistance updates
Network sessions

HELP

How offline communication works
Why messages may be delayed
How to connect devices
How to verify a contact
How to manage battery usage
How to use offline maps
Privacy explanation
Troubleshooting

ADVANCED

Diagnostics
Export privacy-safe diagnostic report
Application version
Protocol version
Open-source licences

DATA MANAGEMENT

Export permitted personal data
Delete local history
Remove cloud account
Delete local profile

Require appropriate confirmation for destructive actions.

Explain the consequences before deletion.

============================================================
SECTION 34 — ACCESSIBILITY
============================================================

Design for users with diverse physical, visual and cognitive needs.

Support:

- Android TalkBack
- Screen-reader labels
- Large text
- High contrast
- Reduced motion
- Clear focus order
- Large touch targets
- Keyboard navigation on the dashboard
- Accessible form errors
- Text alternatives for visual statuses
- Meaningful content descriptions
- Colour-independent indicators

Avoid:

- Tiny buttons
- Excessive technical language
- Colour-only alerts
- Unlabelled icons
- Essential swipe-only actions
- Text embedded inside images
- Automatic dismissal of critical information

Test at increased font scale.

Test Nepali text wrapping.

Test high-contrast modes.

Test small screens.

Test one-handed use.

============================================================
SECTION 35 — ERROR HANDLING
============================================================

Implement clear error states.

ERROR:
Bluetooth disabled

MESSAGE:
Nearby communication is unavailable because Bluetooth is off.

ACTION:
Open Bluetooth settings.

ERROR:
No nearby devices

MESSAGE:
No participating devices have been found yet. You can still write
messages and send them when a connection becomes available.

ACTION:
Try again.

ERROR:
Permission denied

MESSAGE:
MeshLink needs nearby-device access to discover compatible phones.

ACTION:
Review permissions.

ERROR:
Recipient unavailable

MESSAGE:
Your message is saved on this device and will wait for a delivery
opportunity.

ACTION:
View message details.

ERROR:
Message expired

MESSAGE:
This message expired before delivery was confirmed.

ACTION:
Review and send again.

ERROR:
Storage almost full

MESSAGE:
Available storage is low. New map downloads and relay storage
may be limited.

ACTION:
Manage storage.

ERROR:
Identity changed

MESSAGE:
This contact's identity has changed. Verify the new identity before
sharing private information.

ACTION:
Verify contact.

ERROR:
Cloud unavailable

MESSAGE:
Online synchronisation is unavailable. Local communication can
continue when nearby connections are available.

ACTION:
Retry later.

ERROR:
Location unavailable

MESSAGE:
Your current location could not be determined.

ACTION:
Select a landmark or continue without location.

Every recoverable error must provide a meaningful next action.

============================================================
SECTION 36 — NETWORK SIMULATOR
============================================================

Develop a separate research simulator.

Use Python or another appropriate language.

The simulator must model:

- Number of devices
- Device movement
- Connection probability
- Contact duration
- Message generation
- Message expiration
- Copy budget
- Hop budget
- Storage limits
- Relay participation
- Intermittent internet availability
- Message duplication
- Device disconnection
- Device restart
- Acknowledgement return paths

Provide configurable scenarios.

Scenario 1:
Direct two-device exchange.

Scenario 2:
Four-device sequential relay.

Scenario 3:
Two disconnected groups later connected by one carrier.

Scenario 4:
Twenty-five intermittently connected devices.

Scenario 5:
One hundred simulated devices.

Scenario 6:
Low relay participation.

Scenario 7:
Storage-constrained devices.

Scenario 8:
Delayed receipt.

Scenario 9:
Expired message.

Scenario 10:
Intermittent internet gateway.

Compare suitable routing policies:

- Direct delivery
- Bounded replication
- Controlled spray-and-wait

Calculate:

Message delivery ratio
Median delivery time
95th percentile delivery time
Message expiration ratio
Average number of transfers
Duplicate bytes
Storage consumption
Estimated communication workload
Acknowledgement return rate

Do not report simulated battery estimates as measured hardware
battery consumption.

Use reproducible random seeds.

Export:

CSV
JSON
Charts
Scenario configuration
Research report

Clearly separate simulated findings from physical field-test results.

============================================================
SECTION 37 — REAL DEVICE TESTING
============================================================

Create a physical-device test plan.

TEST A — DIRECT CONNECTION

Equipment:
Two compatible Android phones.

Procedure:

1. Install the same development build on both phones.
2. Disable cellular data and disconnect internet access.
3. Leave required local wireless radios available.
4. Create independent local profiles.
5. Start nearby sessions.
6. Discover the second phone.
7. Compare authentication codes.
8. Approve the connection.
9. Send a unique text message.
10. Confirm the message appears on the recipient.
11. Confirm the sender receives the appropriate delivery receipt.
12. Repeat in the opposite direction.

PASS CONDITION:
A real message is exchanged without internet connectivity.

TEST B — MESSAGE QUEUE

1. Disconnect both devices.
2. Compose and send a message.
3. Confirm queued status.
4. Close and reopen the application.
5. Confirm the message remains queued.
6. Reconnect the devices.
7. Confirm delivery.

TEST C — THREE-DEVICE RELAY

Devices:
A, B and C.

1. Establish intended recipient identity between A and C.
2. Enable relay participation on B.
3. Ensure A and C have no direct session.
4. Connect A to B.
5. Create a message addressed to C.
6. Confirm B accepts the encrypted relay envelope.
7. Disconnect A and B.
8. Connect B and C.
9. Confirm C receives and decrypts the message.
10. Confirm B cannot display the private message.
11. Return the receipt through a later exchange.
12. Confirm A shows actual destination delivery.

TEST D — FOUR-DEVICE SEQUENTIAL DELIVERY

A exchanges with B.
B later exchanges with C.
C later exchanges with D.

Verify:

- No direct A-to-D application session.
- Correct destination.
- Message integrity.
- Durable intermediate storage.
- Duplicate suppression.
- Correct acknowledgement state.
- Expiration enforcement.

TEST E — FAILURE RECOVERY

Test:

- Bluetooth turned off during transfer
- User revokes permission
- Application process terminated
- Device restarted
- Storage unavailable
- Connection rejected
- Contact identity changed
- Duplicate transfer
- Delayed acknowledgement
- Incorrect device clock
- Low battery
- Background restrictions

TEST F — USABILITY

Ask consenting test participants to complete:

- Create a profile
- Connect two phones
- Send a message
- Understand queued status
- Send an I'm Safe check-in
- Create a test assistance request
- Disable relay participation

Record completion time, confusion points and errors.

Use fictional requests in controlled exercises.

No actual emergency organisations should receive testing messages.

============================================================
SECTION 38 — AUTOMATED TESTING
============================================================

Create tests for:

- Message state transitions
- Message persistence
- Routing eligibility
- Expiration
- Duplicate suppression
- Copy budget
- Hop budget
- Retry scheduling
- Receipt authentication
- Protocol compatibility
- Database migration
- Contact verification
- Permission states
- Relay consent
- Gateway consent
- Privacy settings
- Language selection
- UI navigation
- Accessibility
- Backend permissions
- Synchronisation conflicts

Implement fake transport providers for deterministic automated tests.

Keep fake transport implementations confined to testing and explicitly
labelled development builds.

Never silently fall back to fake peers in production.

Create continuous integration workflows for:

- Android build
- Unit testing
- Static analysis
- Backend testing
- Dashboard testing
- Formatting
- Dependency review
- Secret detection

Report real test results.

============================================================
SECTION 39 — PERFORMANCE TARGETS
============================================================

Treat these as initial engineering targets requiring measurement.

- Fast cold start on representative Android devices.
- Responsive offline conversation history.
- Durable message queue without loss after normal process restart.
- No duplicate messages displayed for repeated valid transfers.
- Bounded relay storage.
- No uncontrolled retry loops.
- No unnecessary continuous discovery when a session is stopped.
- Smooth scrolling in long conversations.
- Accurate status representation.
- Graceful recovery after connectivity interruptions.
- Usable layout at increased font sizes.

Create a benchmark document containing:

Device model
Android version
Application version
Transport version
Battery conditions
Network conditions
Test duration
Number of messages
Message sizes
Number of successful deliveries
Number of failures
Latency distribution
Storage usage
Observed limitations

Never invent performance results to meet a target.

============================================================
SECTION 40 — DEVELOPMENT ENVIRONMENT
============================================================

Inspect the development environment before installing dependencies.

Create a setup guide for Windows 11.

Include:

1. Git installation and verification.
2. Android Studio installation.
3. Compatible Android SDK installation.
4. Compatible JDK configuration.
5. Gradle wrapper setup.
6. Android device developer-mode setup.
7. USB debugging for the owner's test phones.
8. ADB device verification.
9. Python installation.
10. Python virtual environment.
11. Node.js compatible version.
12. Package manager selection.
13. Docker installation for local backend development.
14. Environment variable configuration.
15. Database startup.
16. Database migrations.
17. Android development build.
18. Test execution.
19. Dashboard startup.
20. API startup.

Provide exact commands that match the actual repository.

Do not generate commands for files or scripts that do not exist.

Create:

README.md
docs/setup/windows.md
docs/setup/android.md
docs/setup/backend.md
docs/setup/dashboard.md
docs/testing/physical-devices.md

Include troubleshooting instructions for common development errors.

============================================================
SECTION 41 — DOCUMENTATION
============================================================

Maintain these documents throughout development.

1. Product Requirements Document
2. Software Requirements Specification
3. System Architecture Document
4. Database Schema
5. Networking Protocol Specification
6. Transport Integration Guide
7. Message Lifecycle Specification
8. Threat Model
9. Privacy Design
10. UI Design System
11. Screen-by-Screen UX Specification
12. API Documentation
13. Accessibility Checklist
14. Physical Device Test Plan
15. Simulation Methodology
16. Performance Benchmark Report
17. Deployment Guide
18. Known Limitations
19. Product Roadmap
20. Research Opportunities
21. Architecture Decision Records
22. Open-Source Licence Inventory

Include Mermaid diagrams for:

- System architecture
- Connection sequence
- Message lifecycle
- Store-and-forward delivery
- Receipt return path
- Database relationships
- Optional gateway synchronisation
- Assistance request lifecycle

Keep documentation synchronised with actual implementation.

============================================================
SECTION 42 — DEVELOPMENT MILESTONES
============================================================

Develop in the following order.

MILESTONE 0 — Architecture

Deliver:

- Product specification
- Architecture decisions
- Repository structure
- Android build configuration
- Dependency compatibility report
- Privacy and threat model
- Permission matrix

MILESTONE 1 — Working two-phone communication

Deliver:

- Native Android project
- Local profile creation
- Permission handling
- Nearby discovery
- Connection approval
- Authentication code comparison
- Real text transmission
- Received message display
- Basic diagnostics

Do not spend excessive time on dashboard visuals before this works.

MILESTONE 2 — Durable offline messaging

Deliver:

- Room database
- Conversation history
- Local message queue
- Retry management
- Persistent drafts
- Delivery state machine
- Process restart recovery

MILESTONE 3 — Private communication and identity

Deliver:

- Reviewed cryptographic design
- Contact identity verification
- End-to-end encrypted message envelopes
- Protected key storage
- Receipt verification
- Identity change handling

MILESTONE 4 — Store-and-forward relaying

Deliver:

- Relay consent
- Encrypted relay storage
- Three-device delivery
- Four-device sequential exchange
- Expiration
- Duplicate suppression
- Copy and hop budgets
- Acknowledgement return

MILESTONE 5 — Complete mobile UI

Deliver:

- Final design system
- Onboarding
- Home
- Chats
- Nearby
- Contacts
- Settings
- Dark mode
- Nepali localisation
- Accessibility

MILESTONE 6 — Community features

Deliver:

- Check-ins
- Family circles
- Group communication
- Assistance requests
- Request updates
- Privacy controls

MILESTONE 7 — Offline maps

Deliver:

- Map rendering
- Downloadable regions
- Location controls
- Saved landmarks
- Community resource records
- Source and freshness indicators

MILESTONE 8 — Online services

Deliver:

- Optional accounts
- Backend API
- Cloud synchronisation
- Internet-assisted delivery
- Gateway controls
- Online and offline deduplication

MILESTONE 9 — Organisation dashboard

Deliver:

- Authentication
- Organisation access management
- Assistance request workflow
- Resource management
- Map overview
- Announcements
- Audit history

MILESTONE 10 — Research and optimisation

Deliver:

- Network simulator
- Reproducible experiments
- Physical device benchmarks
- Battery testing
- Reliability analysis
- Accessibility evaluation

MILESTONE 11 — Controlled pilot readiness

Deliver:

- Independent security review plan
- Privacy review
- User documentation
- Known limitations
- Pilot procedures
- Test participant consent materials
- Recovery procedures
- Support procedures
- Release candidate

MILESTONE 12 — Public release readiness

Deliver:

- Production build configuration
- Release signing procedure
- Store listing preparation
- Privacy disclosures
- Deployment automation
- Monitoring
- Incident response documentation
- Long-term maintenance plan

Do not declare public release readiness if critical tests remain
unverified.

============================================================
SECTION 43 — HACKATHON DEMONSTRATION MODE
============================================================

Create a dedicated demonstration environment.

Use real physical devices for the main demonstration.

Prepare four devices labelled:

A — Sender
B — Relay 1
C — Relay 2
D — Recipient

Demonstration sequence:

1. Show that external internet access is unavailable.
2. Show the four installed applications.
3. Show independent device identities.
4. Show that no direct sender-to-recipient session exists.
5. Demonstrate an actual A-to-B transfer.
6. Disconnect A.
7. Demonstrate an actual B-to-C exchange.
8. Demonstrate an actual C-to-D exchange.
9. Open the received message on D.
10. Demonstrate the return of the destination receipt.
11. Display actual recorded transfer events.
12. Explain the limitations honestly.

Provide a separate research demonstration using the simulator.

Show a larger simulated network with configurable devices.

Clearly distinguish simulation from the physical demonstration.

Create a backup demonstration recording only after the physical
test has genuinely succeeded.

Prepare:

- Three-minute presentation
- Five-minute presentation
- Technical architecture explanation
- Innovation comparison
- Live demonstration checklist
- Judge question bank
- Research results
- Future scalability plan
- Honest limitations

============================================================
SECTION 44 — QUALITY AND COMPLETION RULES
============================================================

For every completed milestone:

1. List all created files.
2. List all modified files.
3. Explain significant architecture decisions.
4. Provide build commands.
5. Run available automated tests.
6. Report passing tests.
7. Report failing tests.
8. Identify untested functionality.
9. Identify physical-device requirements.
10. Document remaining limitations.
11. Update ROADMAP.md.
12. Update CHANGELOG.md.
13. Update project documentation.
14. Provide instructions for verifying the milestone.

Do not mark tasks complete because a screen exists.

A screen connected only to sample data is a UI prototype.

A transport implemented only through local simulation is a simulation.

A successful build is not proof of successful device communication.

A successful direct connection is not proof of multi-hop delivery.

A server acknowledgement is not proof of recipient delivery.

A destination acknowledgement is not proof that a person has read
the message.

Maintain these distinctions everywhere.

============================================================
SECTION 45 — INITIAL EXECUTION INSTRUCTION
============================================================

Begin development now.

First inspect the existing workspace and available tools.

If a repository exists:
Review its structure and preserve unrelated existing work.

If the workspace is empty:
Initialise the project structure.

Create a persistent development task tracker.

Read current official documentation for selected dependencies.

Complete Milestone 0.

Then proceed immediately to Milestone 1.

Build a minimal working native Android application that can demonstrate
real two-phone offline communication.

Do not stop after producing a written plan.

Implement actual project files.

Run all available builds and tests.

If Android hardware is unavailable:

- Complete the implementation that can be developed locally.
- Run deterministic automated tests.
- Create a physical-device verification checklist.
- Mark real-device communication as unverified.
- Continue independent development work that does not depend on
  a successful physical-device result.

Do not fabricate credentials, API keys, connected devices or test results.

Do not replace the native Android application with a browser mockup.

Do not prematurely build unrelated landing-page animations.

Preserve all long-term requirements while delivering functional
milestones incrementally.

At the end of each development session, create or update:

PROJECT_STATUS.md

Include:

Current milestone
Completed features
Working features verified by tests
Features requiring physical verification
Known bugs
Technical debts
Next implementation steps
Exact commands to resume development

The objective is to build a trustworthy communication product that can
be evaluated through reproducible evidence.

BEGIN IMPLEMENTATION.