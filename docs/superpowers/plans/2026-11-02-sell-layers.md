# Sell Layers Implementation Plan

> **For agentic workers:** Use executing-plans to implement task by task.

**Goal:** Provide listing creation for SellScreen without changing UI.
**Architecture:** Domain sell types and SellRepository, catalog multipart implementation and existing DataCatalogComponent binding. Reuse HomeRepository for categories.
**Tech Stack:** Kotlin Multiplatform, Ktor, kotlinx.serialization, kotlin-inject.
**Spec:** docs/superpowers/specs/2026-11-02-sell-layers-design.md

## Global Constraints

MAD currency, MA shipping, Long minor amounts, no presenter changes, no new module.

## Review Focus

Auction fields must be absent for fixed prices; shipping fields absent for pickup; binary bytes and filenames preserved; invalid media rejected before network; both response variants and HTTP failures handled.

## Task 1: Listing creation

- [x] Add repository tests for multipart auction/shipping, fixed price/pickup, response decoding, invalid uploads and server failures. Run to observe missing implementation.
- [x] Add domain sell models and suspend SellRepository.createListing(CreateListing): CreatedListing.
- [x] Add catalog multipart request builder, serializable creation response, and SellRepositoryImpl using AppDispatchers.io.
- [x] Bind implementation in DataCatalogComponent.
- [x] Run :data:catalog:testAndroidHostTest and :shared:compileAndroidMain; review diff.

## Execution record

Baseline catalog tests passed. Work in current workspace; preserve unrelated font changes. User authorized proceeding with the scope. No commit or publication requested.

Verification: 8 catalog tests passed (4 new sell tests); shared Android DI integration and catalog iOS simulator sources compiled. Existing SellPresenter persistent-list add/remove deprecation warnings remain. Independent read-only review found no actionable findings. git diff --check passed. No live listing was created.
