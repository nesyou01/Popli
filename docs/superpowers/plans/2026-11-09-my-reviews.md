# My Reviews Implementation Plan

> **For agentic workers:** Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Add API-backed written reviews data and domain layers.
**Architecture:** Extend existing ProfileRepository using typed DTOs and internal mappers. Reuse Page and PublicUser.
**Tech Stack:** Kotlin Multiplatform, Ktor, kotlinx.serialization, kotlin.test.
**Spec:** docs/superpowers/specs/2026-11-09-my-reviews-design.md

## Global Constraints

No UI wiring, new dependencies, or changes to received reviews. Nullable comment/date/image/average. Page >=1; perPage 1..50; rating 1..5; comment <=2000 characters.

## Review Focus

Empty lists; empty summary; nullable fields; null update comment must clear an existing comment; authentication/authorization/not-found/validation errors must propagate.

### Task 1: Written review repository contract and implementation

Files: domain/user/models/MyReview.kt, MyReviewsFilter.kt, MyReviewsSummary.kt; domain/user/repositories/ProfileRepository.kt; data/user/responses/MyReviewResponse.kt, MyReviewsSummaryResponse.kt; requests/UpdateReviewRequest.kt; mappers/MyReviewMappers.kt; repositories/impl/ProfileRepositoryImpl.kt; commonTest/ProfileMyReviewsRepositoryTest.kt. Update existing FakeBidsRepository for new abstract methods.

Interfaces: getMyReviews(page: Int = 1, perPage: Int = 20, filter: MyReviewsFilter = All): Page<MyReview>; getMyReviewsSummary(): MyReviewsSummary; updateMyReview(reviewId: Long, rating: Int, comment: String?): MyReview; deleteMyReview(reviewId: Long): Unit.

- [x] Write repository tests for list defaults, each filter, pagination validation, empty pages, summary values and null average, update payload/returned review, delete null data, validation, and server failures.
- [x] Run :data:user:testAndroidHostTest; expect missing methods before implementation.
- [x] Implement models, DTOs, mappings and repository methods. Send null comments explicitly. Update existing test fake.
- [x] Run :data:user:testAndroidHostTest :ui:profile:testAndroidHostTest :shared:compileAndroidMain; expect success.
- [x] Review diff and run git diff --check. Leave changes uncommitted for user review.

Execution: user authorized implementation with “do it”; run inline in the shared workspace, preserving pre-existing changes. No additional approval handoff or agent delegation.

Ruling: existing ProfileBidsRepositoryTest exposed missing getBids pagination guards; add the same page/perPage validation used by reviews to satisfy the existing contract. Eight new reviews tests passed on the first implementation run.

Complete: contract tests failed before implementation; Unicode boundary regression failed before correction. Final managed Gradle run passed :data:user:testAndroidHostTest, :ui:profile:testAndroidHostTest and :shared:compileAndroidMain. Review corrected UTF-16 character counting; git diff --check passed. Changes remain uncommitted.
