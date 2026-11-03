# Sell Screen Integration Implementation Plan

> **For agentic workers:** Use executing-plans to implement this plan task-by-task.

**Goal:** Make the complete sell form publish real listings.
**Architecture:** SellPresenter owns individual remembered fields and constructs SellState directly, with category loading, publishing, events, and composition-scoped work. Shared, state-driven content uses FileKit Compose dialogs for image selection, with small platform image validation/settings helpers. Extend existing category models for metadata.
**Tech Stack:** Kotlin Multiplatform, Circuit, Compose, Ktor, kotlin-inject, Android photo picker, iOS PhotosUI.
**Spec:** docs/superpowers/specs/2026-11-03-sell-screen-integration-design.md

## Global Constraints

MAD currency; Morocco shipping; 1–10 JPEG/PNG/WebP photos, each <=5 MiB and <=4096 pixels per side; amounts <=999999999999 minor units. No backend changes or live publishing. Preserve unrelated edits. User approved implementation with “go”; execute inline in this checkout, without commits or publication.

## Review Focus

Duplicate taps must produce one request; cancellation must leave the form usable; stale category attributes must not leak; money conversion must be exact; selection cancellation/read failures must preserve existing photos.

### Task 1: Category metadata and validated draft

Files: domain/home/models/Category.kt; data/home/responses/CategoryResponse.kt; data/home/mappers/HomeMappers.kt; ui/home/sell/SellState.kt and SellDraft.kt; ui/home/commonTest/.../SellDraftTest.kt; ui/home/build.gradle.kts.

Interfaces: CategoryAttribute(key, label, type, options, isRequired); SellState.toListing(now: Instant): CreateListing?; parsePriceMinor(String): Long?.

- [x] Add host-test configuration and failing tests for exact amounts, invalid inputs, both listing methods/delivery modes and required category attributes.
- [x] Run :ui:home:testAndroidHostTest to observe missing draft mapping.
- [x] Extend category response/domain mapping with default-empty attributes; implement validated empty draft, domain mapping and attribute validation.
- [x] Run focused host tests to green.

### Task 2: Presenter lifecycle and submission

Files: ui/home/sell/SellFormController.kt, SellPresenter.kt, SellState.kt; commonTest/.../SellFormControllerTest.kt.

Interfaces: SellFormController(HomeRepository, SellRepository), state, suspend loadCategories(), suspend publish(), onEvent(SellEvent); presenter launches work in composition scope.

- [x] Add failing coroutine tests using fake repositories for category retry, duplicate submission, success gating, failure draft retention and cancellation.
- [x] Observe failures; implement controller and presenter wiring with cancellation propagation and guarded edits.
- [x] Run controller and draft tests.

### Task 3: Real UI and media selection

Files: ui/home/sell/SellUi.kt; components/SellMedia.kt, SellItemDetails.kt, SellReview.kt, SellReviewDetails.kt, SellBars.kt, SellAttributes.kt, SellDate.kt; ui/common/media/ImagePicker.kt and platform actuals; ui/resources strings; ui/common and ui/home build files.

Interfaces: rememberImagePicker(onResult: (List<ListingMedia>) -> Unit, onError: () -> Unit): (Int) -> Unit, plus a platform back guard; pure SellUi content remains state-driven.

- [x] Add media acceptance tests to controller before replacing demo photos.
- [x] Implement FileKit image selection with bounded reads and image validation; wire previews/removal to actual bytes.
- [x] Render live category IDs/conditions/attributes; show loading/error/retry states and true confirmation; block submission editing/back and prevent duplicate requests.
- [x] Use local timezone for dates and reset initial dates relative to now; remove demo-only media file/references.
- [x] Compile Android shared DI and iOS simulator sources; run host tests and existing catalog tests.

### Task 4: Review and verification

- [x] Fresh read-only review against spec and plan, resolve important findings.
- [x] Run focused verification for changed code, git diff --check, and document any device/runtime limitations.

## Execution ledger

Ruling: The user’s “go” authorizes executing the approved design and necessary implementation planning inline; no further planning or worktree approval round is needed. Work in the current checkout so changes are directly reviewable.
Pre-flight: Task 1 supplies SellState/domain mapping consumed by Task 2; Task 3 renders Task 2 state and sends events. Category metadata is available from existing categories endpoint. No interface conflict.

Task 1: complete — draft tests failed on missing mapping, then passed. Category metadata decoded and sorted in data/home tests.
Task 2: complete — repository fakes cover duplicate requests, response-gated success, failure retention, cancellation and category retry.
Task 3: implemented — Android DI, iOS sources and catalog tests passed; timezone round-trip test passed. Final aggregate verification follows navigation interception update.
Ruling: Use the existing NavigationEvent dispatcher on both platforms for back interception — native iOS gestures bypass pointer consumption alone.
Ruling: Catalog regression tests had a missing io.ktor.client.engine.mock.toByteArray import — restored the import to run the existing multipart tests.
Device check: adb reports no attached Android devices. iOS application bootstrap is pre-existing empty content, so picker interaction is not device-verified.

Final review: independent read-only review found no important or critical findings. Minor items deferred: comma decimal category attributes (dot input is accepted, matching backend); explicit empty picker selection/read-failure preservation test cases (implementation and invalid-media preservation reviewed).
Final: Ruling: device picker/gesture runtime behavior cannot be verified without a device; report this limitation. iOS bootstrap, live publishing, unrelated fonts and alternative picker libraries remain outside this approved scope.
Final verification caught an absent untracked Android picker source. No code/configuration evidence explained its disappearance; restored the reviewed implementation and reran the same aggregate verification rather than relying on the previous pass.

Final result: 20 focused host tests passed (10 sell, 2 category metadata, 8 catalog). Shared Android DI and sell iOS simulator sources compile, no warnings in final bounded output. git diff --check passed. No live listing was created; changes remain uncommitted in the current checkout.

## FileKit amendment

User requested FileKit for media selection. Replace custom Android Activity Result and iOS PhotosUI launchers with FileKit 0.16.0 Compose dialogs. Keep domain media, MIME/size/dimension checks, loading/error/cancellation behavior, and iOS compatible representation. Picker selection limits now follow the remaining photo slots. Remove the direct activity-compose dependency from ui:common.

Reader tests added before implementation: bytes preserved, exact 5 MiB accepted, oversize reads stop at 5 MiB + 1 and close sources, and empty sources rejected/closed. Initial test compilation exposed the missing shared reader.

Ruling: FileKit 0.16.0's inline withScopedAccess helper targets JVM 21, while Popli targets JVM 17. Use its public non-inline start/stop scoped-access methods in try/finally instead of changing the project's JVM target.

FileKit amendment complete: 18 ui:common/ui:home host tests passed (including 4 new bounded-reader tests), iOS sell sources compiled without warnings, and Android debug APK assembled successfully. Merged Android manifest includes FileKitInitializer. Independent FileKit-focused review found no important correctness issues. Native picker interaction remains unverified on devices. No live listing or commit created.

## Presenter ownership amendment

User requested moving SellFormController into SellPresenter. Retain SellState directly in present(), own local suspend category loading/publishing functions and event handling there, and delete SellFormController. Replace controller tests with Circuit presenter tests that drive real emitted event sinks and FakeNavigator, covering publication, duplicate taps, retries, cancellation, category changes, media preservation and navigation. No production test-only state seed.

Before the move, presenter tests exposed missing Android host-test defaults; enable isReturnDefaultValues for Circuit's documented JVM test setup.

Presenter tests passed before and after moving controller logic. Removed SellFormController and its seeded-state unit tests; direct presenter tests use the public event sink without production test-only hooks. Android DI and iOS simulator compilation passed after the move.

User steering: use LoginPresenter as reference. Keep retained draft in present(), launch coroutine work from event handlers, move network operations to private suspend presenter methods, use currentLoadingManager.withLoading for publishing, and report localized failures through LocalSnackbarHostState. Keep category loading nonblocking with inline retry state. Preserve cancellation propagation and clear publishing state before suspending for snackbar dismissal so retry remains possible.

Presenter amendment verified: 14 sell host tests pass (9 presenter event/lifecycle tests, 4 draft tests, 1 timezone test); shared Android DI and iOS simulator sell sources compile with no warnings in final bounded output. Category-load edit preservation regression observed failing then passing. Shared loading/snackbar test observed failing then passing. Composition disposal cancels the repository request and resets shared loading. Independent final review found no important issues. git diff --check passed. No controller or controller-test references remain in ui/home; no commit or live publish was made.

## Direct state-return amendment

User explicitly requested individual fields and direct SellState construction like LoginPresenter. Removed the remembered/retained SellState holder and all copies from SellPresenter. Inputs, category state, progress and errors are individual remembered values. Return SellState with explicit parameters and trailing event sink. Build a fresh input snapshot only on Continue to reuse existing validation against current fields, rather than stale emitted state. Private publish accepts immutable CreateListing, loading/snackbar dependencies, and success/failure/completion callbacks, with cancellation propagation and busy cleanup before snackbar display. Category loading effect changes only category fields and remains editable. Existing 14 presenter/draft/date tests cover behavior; no new production test hooks.

Direct state-return amendment verified: all 14 sell host tests pass; shared Android DI and iOS simulator sell sources compile. Review found no important issues. Category attribute ordering regression was observed failing then passing after clearing attributes before publishing the new category ID. No remembered SellState, MutableState<SellState>, retain, or copy calls remain in SellPresenter. git diff --check passed.
