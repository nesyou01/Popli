# Room Foundation Implementation Plan

> **For agentic workers:** Use executing-plans to implement this plan task-by-task.

**Goal:** Provide the approved minimal Room foundation on Android and iOS.

**Architecture:** Shared schema, DAO, constructor and database configuration in `data:core`; platform builders and singleton providers in `shared`, matching DataStore construction.

**Tech Stack:** Room 2.8.5, SQLite bundled driver 2.7.1, KSP, kotlin-inject.

**Spec:** `docs/superpowers/specs/2026-11-06-room-foundation-design.md`

## Global Constraints

Version 1, `popli.db`, empty `database_metadata` string key/value table, schema export, no destructive fallback or feature integration.

## Review Focus

Missing metadata returns null; upserting replaces the same key; deletion leaves other keys intact; values survive closing and reopening; iOS storage directory exists before opening.

### Task 1: Schema and persistence

Files: version catalog, `data/core/build.gradle.kts`, `data/core/src/commonMain/kotlin/com/nesyou/popli/data/core/database/`, `data/core/src/iosTest/kotlin/com/nesyou/popli/data/core/database/PopliDatabaseTest.kt`.

- [x] Add catalog dependencies, Room plugin, all-target KSP, exported schemas, and native test dependencies.
- [x] Write tests for missing keys, upsert, deletion isolation and file persistence; attempt the simulator tests before implementation.
- [x] Add `DatabaseMetadata(key: String, value: String)`, `DatabaseMetadataDao` with suspend `get(key): String?`, `upsert(metadata)` and `delete(key)` methods, and `PopliDatabase.metadataDao()`.
- [x] Add `createPopliDatabase(builder: RoomDatabase.Builder<PopliDatabase>)` using bundled SQLite and Dispatchers.IO.
- [x] Run native persistence tests and compile Android.

### Task 2: Platform integration

Files: Android/iOS `PlatformSharedAppComponent`, common `SharedAppComponent`, Android/iOS database builder files in `shared`.

- [x] Provide platform builders using Android application context and iOS Application Support with directory creation.
- [x] Provide singleton `PopliDatabase` and `DatabaseMetadataDao` in the shared application component.
- [x] Compile shared Android and iOS simulator modules, review generated schema and injection, and check the diff.

## Execution record

User approved implementation with “do it.” Execute in this workspace, preserving unrelated pending changes. No extra approval round or commits are needed for this reversible implementation. Verification runs through the Gradle wrapper skill. Review directly unless independent review is needed.

Persistence tests passed on the iOS simulator. Read-only review found no material issues; platform builder runtime coverage and DI identity remain compile-verified rather than runtime-tested. Construction uses a named factory to keep SQLite policy off a third-party extension receiver.

Final verification: `:data:core:iosSimulatorArm64Test` passed (2 tests, zero failures); `:androidApp:compileDebugKotlin`, `:shared:compileKotlinIosSimulatorArm64`, and `:shared:compileKotlinIosArm64` passed. `git diff --check` passed. No unrelated user edits were changed.
