# Favorites Implementation Plan

> **For agentic workers:** Use superpowers:executing-plans to implement task-by-task.

**Goal:** Implement mixed saved items in existing catalog and domain modules.
**Architecture:** Domain favorites models and repository; catalog DTOs, mappers, HTTP implementation and DI binding.
**Tech Stack:** Kotlin Multiplatform, Ktor, kotlinx.serialization, kotlin-inject.
**Spec:** docs/superpowers/specs/2026-11-05-favorites-design.md

## Global Constraints
No new Gradle modules. No UI changes. Preserve existing auction API compatibility. API pagination accepts 1..50 items.

## Review Focus
Mixed item IDs must route mutations by item type. Nullable values must survive mapping. Aggregate counts differ from filtered totals. Invalid pagination must fail before networking. HTTP failures must propagate.

### Task 1: Favorites contract and implementation
Files: domain/favorites/models and repositories; data/catalog responses/FavoritesResponse.kt, mappers/FavoriteMappers.kt, repositories/FavoritesRepositoryImpl.kt; catalog FavoritesRepositoryTest.kt; DataCatalogComponent.kt; ProfileRepository and implementation.
Interfaces: getFavorites(page: Int = 1, perPage: Int = 20, filter: FavoritesFilter = All): FavoritesPage; setAuctionFavorite(auctionId: Long, isFavorite: Boolean); setProductFavorite(productId: Long, isFavorite: Boolean).
- [x] Write tests covering mixed payloads, filter and page parameters, counts, nulls, exact minor prices, mutation routes/methods, validation and errors.
- [x] Run tests and confirm missing implementation fails.
- [x] Add domain types, DTOs, mapping, repository, and DI; remove old profile favorites methods.
- [x] Run catalog tests and shared Android compilation; inspect diff for caller compatibility.

Validation: existing catalog baseline passed; new tests initially failed for missing favorites types; final catalog tests and shared Android compilation passed. Independent review reported no actionable findings. Changes remain uncommitted in the current workspace.
