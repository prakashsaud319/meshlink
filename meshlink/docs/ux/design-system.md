# Initial design system

Use navy #10243A, interactive blue #1263CE, background #F5F7FA, white surfaces, secondary text #526174. Native scalable text, minimum 48dp targets, 56dp buttons, 16dp cards and 20dp padding. Delivery labels always contain text; no color-only state. No decorative discovery animation. Original vector node logo is included.

Implemented navigation: Home, Chats, Nearby, Map, More. Maps and assistance explicitly explain unavailable status. Nearby lists only actual callbacks. The interface never presents an unimplemented check-in as sent. Initial Nepali resources now cover every English key; native-speaker review remains required. Full onboarding, dark theme, icon variants and screen-by-screen UX remain M5 work.

Accessibility checklist pending physical evaluation: TalkBack order, all text at 200% scale, contrast calculations, landscape, large display, keyboard/insets, touch targets, visible focus, status announcements and navigation semantics. No claim of completed accessibility audit.

The supplied [navigation reference](navigation-reference.png) is retained as a product-flow reference. Its map, check-in, assistance and tracking nodes are future scope; no screen or diagram is treated as proof of implemented radio communication or emergency response. The Kotlin foundation keeps the five stable destinations and implements profile/nearby/chat/diagnostics behavior first.
