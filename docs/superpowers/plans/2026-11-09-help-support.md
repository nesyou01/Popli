# Help & Support

User-supplied design: implement in Compose with dummy data and no search. Match the lavender hero, headset illustration, two contact cards, five outlined topic rows and lower chat prompt. Reuse MaterialTheme, Lucide icons, localized ui:resources strings, Circuit factories and profile navigation. Dummy chat/email/topic taps show local sample information; do not contact external services.

- [x] Add presenter tests for selecting/dismissing each dummy article and Back navigation; verify failure before implementation.
- [x] Create HelpSupportScreen, presenter/state, screen UI and reusable support components. Register factories and route ProfileEvent.HelpSupport.
- [x] Generate and save the headset illustration in project resources. No phone chrome or search field.
- [x] Verify profile tests, shared Android compilation and diff checks. Leave uncommitted.

Verification: presenter tests initially failed before implementation; profile host tests and shared Android compilation pass. Review corrected the footer action placement and added a stacked fallback for narrow layouts/large text. Headset asset saved to ui:resources. No external messages or API calls. No device screenshot validation performed. Changes left uncommitted.
