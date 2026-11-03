# Sell screen integration

## Intent and scope

Connect the complete existing sell flow to the implemented domain/data layers. A seller selects real photos, supplies listing details, reviews them, and publishes an auction or fixed-price listing. Success appears only after a successful creation response. Preserve the five-step layout and existing repository architecture.

## Approaches

The user selected the complete flow over connecting categories and publishing alone. For media, use FileKit.

## Data and state

Inject HomeRepository and SellRepository into SellPresenter through existing kotlin-inject factories. Load categories with loading, empty, error and retry states; select by category ID rather than a hardcoded label. Use ProductCondition values with localized labels. Initialize a blank draft without demo photos or text. Initialize auction dates relative to the current time, and interpret date/time selection in the device timezone.

Map the draft to CreateListing. Parse decimal MAD amounts exactly to Long minor units, rejecting overflow, non-positive amounts and excess fractional digits. Require finite positive package measurements for shipping; omit shipping fields for pickup and auction fields for fixed-price listings. Require an actual category, title, description, valid media and applicable pricing/delivery fields before submission. Auction start must be in the future and end after start. Backend field and category-specific validation remains authoritative; show actionable API validation messages where available.

Retain the draft across recomposition and navigation as supported by Circuit. Transient work belongs to the presenter lifecycle; cancellation propagates rather than appearing as an error. Disable duplicate publish attempts and editing/navigation during an active submission, including system back. Keep the draft on failure and allow an explicit retry. Do not automatically retry a create request, since the API has no established idempotency contract. Keep the CreatedListing receipt and show a genuine confirmation after success; Done returns to the previous screen.

The local backend ProductAttributeService requires category-specific attributes when definitions mark them required; CategoryResource already exposes their metadata when loaded. Extend category domain/response models and the relevant existing category fetch as needed to consume this metadata. Render text, integer, decimal or select controls in item details, label required fields, validate by type/options and send values using their API keys. Clear attribute values when the category changes. Include these values in review. This is required for the complete flow, since otherwise some categories cannot be published.

## Media

Use FileKit Compose image selection on Android and iOS, restricted to images, with a maximum of ten images total. Read files off the UI thread and pass platform-independent ListingMedia to shared code. Preview the selected bytes, support removal, and use the first image as the cover. Cancellation leaves the draft untouched. Validate nonempty content, JPEG/PNG/WebP MIME types and the existing 5 MiB per-image limit before adding photos. Bound reads to avoid loading oversized files. Provide a localized error for unsupported images or read failures. Native conversion of HEIC to supported JPEG is permitted as an implementation choice. Optional video is outside this screen's existing controls and is not added.

The backend also limits image width and height to 4096 pixels and each monetary amount to 999999999999 minor units; enforce these limits before submission.

## UI and boundaries

Replace demo confirmation text, media and category choices. Use localized strings from ui:resources and existing theme/components. Display category and publishing progress and errors with retry controls, without discarding entered values. Keep MAD and Morocco shipping constraints from the existing contract. No backend changes, live listing creation, or unrelated font edits.

The iOS entry point currently renders an empty ComposeUIViewController. Implement and compile the iOS picker contract, but repairing the entire iOS application bootstrap is outside this feature; record this limitation in verification.

## Validation

Cover draft mapping, exact currency parsing, both selling methods and delivery modes, invalid input/media, failed submission preserving draft, duplicate submit suppression, category retry, and success only after a repository response. Reuse catalog multipart tests. Compile ui:home and shared Android DI integration, compile the iOS simulator sources, and run focused host tests. Device picker interaction is verified only if a suitable device/simulator is available; report unverified platform behavior explicitly.

## Approval

Complete-flow scope selected by the user. Design approved by the user with “go”.

Amendment: User explicitly requested “Use FileKit library for the media picker”; replace the native launcher implementations while preserving the approved limits and domain upload contract.

Presenter ownership amendment: user requested handling SellFormController in SellPresenter. Retain SellState directly inside present(), and move category loading, publishing, validation guards, and event reduction into the presenter. Follow LoginPresenter: private suspend request methods, composition-scoped launches, shared LoadingManager and localized snackbar reporting for publication failures. Remove the separate controller. Verify behavior through Circuit presenter tests driven by emitted event sinks, without adding test-only constructor parameters.

State-return amendment: user explicitly requested LoginPresenter-style state return without remembering a SellState or using copy. Keep individual remembered input/status fields in present(), construct SellState directly at the return boundary, update fields directly from events, and pass immutable listing inputs plus result/completion callbacks to the private publishing method. No MutableState<SellState>, retained UI-state object, or copy operations in SellPresenter.
