# Edit Profile Implementation Plan

> **For agentic workers:** Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Connect the existing edit profile UI to its domain repository.
**Architecture:** Circuit presenters own repository requests and state. UI uses the existing image picker and displays state; the repository persists session changes.
**Tech Stack:** Kotlin, Compose Multiplatform, Circuit, kotlin-inject.
**Spec:** docs/superpowers/specs/2026-11-10-edit-profile-design.md

## Global Constraints

Keep current layout, resources and local user edits. Reuse rememberImagePicker. Never put password values in navigation results. Re-throw cancellation.

## Review Focus

Failures preserve field drafts; duplicate taps cause one request; clearing phone preserves biography; password validity is verified by server; avatar uploads reject sizes over 2 MiB before submitting.

### Task 1: Persist field edits

Files: edit/field/UpdateProfileFieldPresenter.kt, UpdateProfileFieldState.kt, UpdateProfileFieldValidator.kt, UpdateProfileFieldUi.kt and associated commonTest files.
- [x] Replace demo-dependent presenter tests with repository fixtures covering successful saves, failure/retry, duplicate taps, nullable fields and password arguments.
- [x] Run :ui:profile:testAndroidHostTest and observe missing wiring.
- [x] Inject EditProfileRepository, save before returning, expose saving/error state, validate password inputs without local credentials.
- [x] Run profile tests.

### Task 2: Load profile and upload avatar

Files: edit/EditProfilePresenter.kt, EditProfileState.kt, EditProfileUi.kt, components/EditProfileComponents.kt, me/ProfilePresenter.kt, navigation/UpdateProfileFieldScreen.kt, resources strings and edit commonTest files.
- [x] Add tests for real profile loading, retry, avatar result/size and refresh after field results.
- [x] Implement repository load, image upload, error and loading UI, and profile refresh through navigation results.
- [x] Run :ui:profile:testAndroidHostTest :shared:compileAndroidMain and git diff --check.

Execution: inline, as authorized by “do it”. Retain current workspace to incorporate the existing field UI changes. No commits or branch integration requested.

## Validation and review

Final managed Gradle run: `:ui:profile:testAndroidHostTest --tests com.nesyou.popli.ui.profile.edit.* :shared:compileAndroidMain` succeeded, with 13 edit-profile tests and zero failures. `git diff --check` passed. Independent review found that ordinary field drafts must remain saveable across recreation; corrected while keeping password inputs only in memory.

The full profile test run compiled the shared Android module but reported six failures in unchanged retry/refresh code:
- PoliciesPresenterTest.detailsLoadByIdAndRetryWithServerTitleAndHtml
- PoliciesPresenterTest.retriesFailureAndAllowsAnEmptyList
- MyReviewsPresenterTest.refreshesSuccessfulSummaryWithoutDiscardingPreviousData
- MyReviewsPresenterTest.summaryFailureCanBeRetriedWithoutDiscardingReviews
- HelpSupportPresenterTest.retriesHomeFailureWithoutInventingTopicsOrEmail
- SupportTopicPresenterTest.retriesFailedTopicAndAnswerRequests

These time out waiting for shared ScreenData retry/refresh requests; ScreenData only keys its LaunchedEffect by the holder, so changing its internal retry flag does not restart the effect. That existing shared behavior was outside this edit-profile wiring change. Edit profile owns a keyed load effect, and the overview uses a new key after returning a successful edit.

No commits, pushes, or integration actions were performed. Existing unrelated workspace changes were preserved.

## Follow-up: rememberScreenData

Requested in chat: replace the custom edit-profile load effect with rememberScreenData. Edit profile now uses its data, loading/error state, retry and refresh methods. Restored the shared helper's missing retryAttempt effect key and publish data/loading/error changes atomically, so retries restart and consumers never see completed data still marked loading. The previously listed retry/refresh failures are resolved. Final managed run of :ui:common:testAndroidHostTest :ui:profile:testAndroidHostTest :shared:compileAndroidMain succeeded.

## Follow-up: stored user as the only screen source

Edit profile now loads only getStoredUser() through rememberScreenData and refreshes storage after successful updates. Removed the initial profile GET and the extra GET previously used when updating phone/biography. Regression tests assert no profile GET, no extra read on recomposition, retry for missing storage, and storage refresh after avatar upload. Full profile tests and shared Android compilation passed.
