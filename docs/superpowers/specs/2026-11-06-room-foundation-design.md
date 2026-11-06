# Minimal Room database foundation

## Intent and scope

Add an on-device Room database foundation for Popli on Android and iOS. The user selected infrastructure only. Existing repositories, networking, and DataStore storage retain their current behavior.

## Approaches

Room Multiplatform is the proposed approach because both existing app targets can share the schema and DAO. Android-only Room would leave iOS without the foundation. A separate database module would add overhead for this small initial scope; place the database, entities, DAOs, platform construction, exported schemas, and persistence tests in `shared`, as requested after the initial implementation. The shared database package is `com.nesyou.popli.database`; `data:core` has no Room dependencies.

## Design

- Add Room runtime, compiler, Gradle plugin, and bundled SQLite dependencies through the version catalog. Configure KSP for all existing targets and export schemas to a tracked directory.
- Define `PopliDatabase` version 1, its generated constructor contract, and one `database_metadata` table with a string primary key and string value. Provide suspend read, upsert, and delete DAO operations. This is an infrastructure table, initially empty; it does not duplicate session storage.
- Construct `popli.db` using application context on Android and Application Support storage on iOS, creating the latter directory if necessary.
- Use the bundled SQLite driver and an IO coroutine context. Expose one application-scoped database and metadata DAO through kotlin-inject using the existing platform component pattern.
- Preserve migration safety: export the initial schema and do not enable destructive migration fallback.

## Verification

Compile the affected Android modules and iOS simulator target to verify KSP generation and dependency injection. Add a focused persistence test where the existing test environment supports opening a real Room database, checking upsert, lookup, delete, and persistence across reopening. Report platform validation limitations explicitly.

## Non-goals

No product caching, cart or saved-item storage, synchronization, UI, or changes to authentication persistence.
