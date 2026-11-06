# Product Summary Room Implementation Plan

**Approved scope:** Add product summary storage in `data:catalog`, with database ownership in `shared`. The user explicitly requests dropping tables on version changes; this supersedes the original metadata-preserving migration plan. No API caching, favorite state, feed ordering, or UI changes.

## Task 1: Entity, DAO, mapping and database registration

- [x] Add mapper tests to `ProductContractTest` for complete and missing offers; run and observe missing mapper failure.
- [x] Add public `local/entities/ProductEntity` with product ID primary key, category ID, title, nullable image URL, wire-format condition, nullable offer ID/price in minor units/currency, and `cachedAt` in epoch milliseconds.
- [x] Add public `local/daos/ProductDao` with suspend lookup, batch upsert, deletion, and a cold Flow observing one product ID. Add Room runtime to catalog; compile generated DAO implementations in shared.
- [x] Add internal domain-to-entity mapping in catalog. A summary cannot reconstruct full ProductDetails, so do not invent a reverse mapper.
- [x] Register ProductEntity and ProductDao in PopliDatabase version 2 and provide singleton DAO injection in SharedAppComponent.

## Task 2: Destructive version changes and verification

- [x] Add native tests for lookup, updates, deletion isolation, observed updates, reopening and nullable fields.
- [x] Add native tests opening seeded version 1 and version 3 files, verifying all old tables/data are dropped, version 2 is created, and product storage works afterward. First demonstrate failure with existing configuration.
- [x] Set `fallbackToDestructiveMigration(dropAllTables = true)` in the common database builder. No explicit migration paths are registered.
- [x] Run catalog host tests, shared iOS simulator persistence tests, Android app compilation, and iOS device compilation through the gradle-run wrapper. Preserve exported schemas 1 and 2.
- [x] Independently review the diff; preserve unrelated user font changes. The previously reported authentication host test failure is outside this task and its code remains unchanged.

Verification: Initial mapping compilation failed on the missing mapper; initial native version-change tests failed because old metadata survived and downgrades required a migration. Product persistence test compilation then failed on the missing entity/DAO. After implementation, catalog host tests, shared iOS simulator tests, Android app compilation and iOS device compilation all passed. Independent review found no material issues. `git diff --check` passed. Automatic API caching remains out of scope; timestamps are supplied to the mapper in epoch milliseconds.
