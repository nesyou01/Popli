# Minimal Room database foundation

## Intent and scope

Add an on-device Room database foundation for Popli on Android and iOS. The user selected infrastructure only. Existing repositories, networking, and DataStore storage retain their current behavior.

## Approaches

Room Multiplatform is the proposed approach because both existing app targets can share the schema and DAO. Android-only Room would leave iOS without the foundation. A separate database module would add overhead for this small initial scope; place database ownership, platform construction, exported schemas, and persistence tests in `shared`, as requested after the initial implementation. Feature entities, DAOs, and mappers belong to their data modules; the product summary types are in `data:catalog`. The shared database package is `com.nesyou.popli.database`; `data:core` has no Room dependencies.

## Design

- Add Room runtime, compiler, Gradle plugin, and bundled SQLite dependencies through the version catalog. Configure KSP for all existing targets and export schemas to a tracked directory.
- Define `PopliDatabase` with its generated constructor contract and a `database_metadata` table with a string primary key and string value. Version 2 adds the `products` summary table from `data:catalog`. Metadata is initially empty and does not duplicate session storage.
- Construct `popli.db` using application context on Android and Application Support storage on iOS, creating the latter directory if necessary.
- Use the bundled SQLite driver and an IO coroutine context. Expose one application-scoped database and metadata DAO through kotlin-inject using the existing platform component pattern.
- Export schemas. Per the subsequent explicit user request, use destructive migration with `dropAllTables = true`: version changes without a registered migration path discard all database tables and recreate the current schema, including on downgrades. No migration paths are registered.

## Verification

Compile the affected Android modules and iOS simulator target to verify KSP generation and dependency injection. Add a focused persistence test where the existing test environment supports opening a real Room database, checking upsert, lookup, delete, and persistence across reopening. Report platform validation limitations explicitly.

## Non-goals

No product caching, cart or saved-item storage, synchronization, UI, or changes to authentication persistence.
