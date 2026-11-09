# My Reviews Screen Implementation Plan

> **For agentic workers:** Use superpowers:executing-plans for inline implementation.

**Goal:** Connect the existing My reviews screen to the approved data/domain layer.
**Architecture:** Follow My bids paging with a MyReviewsPager. Presenter owns summary loading, server filters, edit/delete state and mutations. Plain UI renders cards, loading/retry/empty states and dialogs.
**Tech Stack:** Circuit, Compose Multiplatform, Paging, Kotlin coroutines.
**Spec:** User instruction: “wire the data/domain with screen”; repository contract in docs/superpowers/specs/2026-11-09-my-reviews-design.md. This extends the earlier UI exclusion with explicit authorization.

## Global Constraints

Preserve existing design and shared workspace changes. Use server summary independently of loaded rows. Retain input on failures. Cancel obsolete filter loads. Do not remove a review until API success. No new dependencies.

## Review Focus

Server pagination; summary failures and refresh; duplicate mutation taps; filter changes during requests; null comments/images/dates; edits changing filter membership; mutation failures preserving dialogs.

### Task 1: Wire screen end to end

Files: data/user/paging/MyReviewsPager.kt; ui/profile/reviews/MyReviewsPresenter.kt, MyReviewsState.kt, MyReviewsUi.kt; components/MyReviewCard.kt, ReviewFilterTabs.kt, ReviewStatsCard.kt and review dialogs; strings.xml; reviews tests. Remove unused sample reviews.

Interfaces: items Flow<PagingData<MyReview>>; MyReviewsFilter; nullable MyReviewsSummary; pendingDeletion MyReview; editor ReviewEditor; isSubmitting Boolean; mutationError String?; summaryError Boolean. Events carry real MyReview for edit/delete, editor changes, submit/dismiss, summary refresh and retry.

- [x] Write presenter tests for paging/filter, summary values/empty/failure/retry, edit/delete success/failure/duplicate/cancellation and navigation. State tests assert server counts do not depend on a loaded page.
- [x] Run :ui:profile:testAndroidHostTest; confirm new contracts fail before implementation.
- [x] Add pager, presenter, state and API-backed UI; retain null values and localized date rendering; implement edit/delete dialogs and retries.
- [x] Run :data:user:testAndroidHostTest :ui:profile:testAndroidHostTest :shared:compileAndroidMain and diff checks.
- [x] Review final implementation and leave changes uncommitted.

Verification: managed Gradle workflow 952eb42b272c2438e07233163e8542b0 ran :data:user:testAndroidHostTest (13 tests), :ui:profile:testAndroidHostTest (29 tests), and :shared:compileAndroidMain successfully. Initial integration tests failed before wiring. Independent review found filter persistence regression; restored rememberSaveable. Runtime tests cover late request cancellation, leaving-screen cancellation, duplicate mutations, failed drafts/retry, server paging/filtering, and summary retry. git diff --check passed. No commits or device UI validation performed.

## Follow-up: remove edit/delete UI

User requested removal of both dialogs. Removed their card buttons, dialog components, editor/deletion state, mutation events, unused strings, and obsolete mutation presenter tests. Repository update/delete APIs remain available. Review-card shimmer now matches the shorter card. Verification exposed a filter-cancellation regression in the current workspace; paging scope is keyed to the selected filter so obsolete requests are cancelled.
