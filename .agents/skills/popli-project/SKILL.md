---
name: popli-project
description: >-
  Comprehensive guide for the Popli Kotlin Multiplatform (KMP) project.
  Use this skill when working on any code within the Popli codebase — adding
  features, creating new modules, wiring DI components, writing UI with Compose
  Multiplatform, or configuring Gradle builds. Covers architecture, module
  structure, dependency injection, build conventions, and coding patterns.
---

# Popli — Project Guide

**Popli** is a Kotlin Multiplatform (KMP) application targeting **Android** and
**iOS**, built with **Compose Multiplatform** for shared UI and **kotlin-inject**
for compile-time dependency injection.

- **Package:** `com.nesyou.popli`
- **Application ID:** `com.nesyou.popli`
- **Platforms:** Android (minSdk 24, targetSdk 37) · iOS (arm64, simulatorArm64)

> [!NOTE]
> The project is in early scaffolding stage. Circuit navigation, Ktor networking,
> Coil image loading, DataStore, and kotlinx-serialization are declared in the
> version catalog but **not yet wired** into any module.

---

## Module Structure

```text
Popli/
├── androidApp/              # Android application entry point
├── shared/                  # Shared KMP module — common UI + platform DI
│   ├── commonMain/          #   Shared interfaces, AppContent, DI component interfaces
│   └── iosMain/             #   iOS DI components, MainViewController
├── data/
│   └── core/                # Core data layer — scopes, DI runtime
├── ui/
│   └── core/                # Core UI layer — shared Compose dependencies
├── iosApp/                  # Native iOS app (SwiftUI wrapper)
└── gradle/
    └── build-logic/
        └── conventions/     # Custom Gradle convention plugins
```

### Dependency Graph

```text
:androidApp ──► :shared ──api──► :data:core
                       └──api──► :ui:core
```

- `:data:core` — Standalone. Exposes kotlin-inject runtime and scope annotations.
- `:ui:core` — Standalone. Exposes Compose UI and lifecycle dependencies.
- `:shared` — Uses `api()` dependencies to transitively expose both core modules.
- `:androidApp` — Depends only on `:shared`.
- Typesafe project accessors are enabled (`projects.data.core`, `projects.ui.core`).

---

## Dependency Injection — kotlin-inject

The project uses **[kotlin-inject](https://github.com/evant/kotlin-inject) v0.9.0**
with KSP for compile-time DI generation. `generateCompanionExtensions = true` is
set in both `:shared` and `:androidApp`.

### Scope Annotations

Defined in `:data:core` (`com.nesyou.popli.data.core.scopes`):

| Annotation      | Scope                          | Defined in                           |
|:----------------|:-------------------------------|:-------------------------------------|
| `@Singleton`    | Application-level (one per app)| `data/core/.../scopes/Singleton.kt`  |
| `@ActivityScope`| Activity/screen-level          | `data/core/.../scopes/ActivityScope.kt`|

### Component Hierarchy

```text
┌─────────────────────────────────────────────────────────────┐
│  Common Interfaces (shared/commonMain)                      │
│  SharedAppComponent ← base for app-level components         │
│  SharedUiComponent  ← provides AppContent binding           │
└─────────────────────────────────────────────────────────────┘
          ▲                                  ▲
  ┌───────┴────────┐                ┌────────┴────────┐
  │ Android        │                │ iOS              │
  │ @Singleton     │                │ @Singleton       │
  │ AndroidApp-    │                │ IosAppComponent  │
  │ Component      │                │                  │
  │  ↓ parent      │                │  ↓ parent        │
  │ @ActivityScope │                │ @ActivityScope   │
  │ AndroidActivity│                │ IosActivityUi-   │
  │ UiComponent    │                │ Component        │
  └────────────────┘                └──────────────────┘
```

### Creating a New DI Component

1. Define a shared interface in `shared/commonMain` extending `SharedAppComponent`
   or `SharedUiComponent`.
2. Add platform-specific `@Component` classes that extend your shared interface.
3. Use `@Provides` functions for bindings and scope annotations for lifecycle control.
4. Access generated `create()` companion from the component class (companion
   extensions are enabled).

### Wiring Pattern — Android

```kotlin
// Application class
class Popli : Application() {
    val component by lazy { AndroidApplicationComponent.create(this) }
    companion object {
        fun from(context: Context) =
            (context.applicationContext as Popli).component
    }
}

// Activity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val component = AndroidActivityUiComponent.create(
            Popli.from(this),  // parent component
            this               // Activity
        )
        setContent { component.appContent() }
    }
}
```

### Wiring Pattern — iOS

```kotlin
// shared/iosMain
fun MainViewController() = ComposeUIViewController {
    // Wire IosAppComponent → IosActivityUiComponent here
}
```

> [!IMPORTANT]
> iOS `MainViewController` does not currently use the DI components. When adding
> iOS features, wire the component hierarchy similar to the Android pattern.

---

## UI Patterns

### Callable Composable Pattern

UI entry points use an **interface with `@Composable operator fun invoke()`**:

```kotlin
interface AppContent {
    @Composable
    operator fun invoke()
}

@Inject
class SharedAppContent : AppContent {
    @Composable
    override operator fun invoke() {
        // UI content here
    }
}
```

This allows calling the instance like a function: `component.appContent()`.

### Binding UI to DI

In `SharedUiComponent`:

```kotlin
@Provides
@ActivityScope
fun provideSharedAppContent(impl: SharedAppContent): AppContent = impl
```

---

## Build System — Convention Plugins

All build configuration is abstracted into convention plugins in
`gradle/build-logic/conventions/`. Modules only apply plugin IDs.

| Plugin ID              | Purpose                                                  |
|:-----------------------|:---------------------------------------------------------|
| `com.nesyou.kmp`       | KMP setup: iOS targets (arm64 + simulatorArm64), static framework "Shared", `-Xexpect-actual-classes`, Java 17 toolchain |
| `com.nesyou.kmp.library` | Android KMP library: compileSdk + minSdk from version catalog |
| `com.nesyou.android.app` | Android application: compileSdk, minSdk, targetSdk, Java 17 |
| `com.nesyou.compose`   | Compose Multiplatform + Kotlin compose plugin, `includeSourceInformation`, stability config |

### Adding a New Module

1. Create the module directory (e.g., `feature/home/`).
2. Add a `build.gradle.kts` applying the relevant convention plugins:
   ```kotlin
   plugins {
       id("com.nesyou.kmp")
       id("com.nesyou.kmp.library")
       id("com.nesyou.compose")
   }
   ```
3. Register the module in `settings.gradle.kts`:
   ```kotlin
   include(":feature:home")
   ```
4. Add dependencies using typesafe accessors:
   ```kotlin
   commonMain.dependencies {
       api(projects.data.core)
       api(projects.ui.core)
   }
   ```

### KSP for kotlin-inject in KMP Modules

Use the utility function from the convention plugins:

```kotlin
addKspDependencyForAllTargets("me.tatarka.inject:kotlin-inject-compiler-ksp:${libs.getVersion("kotlininject")}")
```

---

## Key Dependencies

| Dependency                | Version   | Status         |
|:--------------------------|:----------|:---------------|
| Kotlin                    | 2.4.21    | ✅ Active       |
| AGP                       | 9.4.1     | ✅ Active       |
| Compose Multiplatform     | 1.12.1    | ✅ Active       |
| kotlin-inject             | 0.9.0     | ✅ Active       |
| KSP                       | 2.3.9     | ✅ Active       |
| Circuit (Slack)           | 0.39.0    | 📦 Declared     |
| Ktor                      | 3.6.0     | 📦 Declared     |
| Coil                      | 3.6.3     | 📦 Declared     |
| kotlinx-serialization     | 1.11.0    | 📦 Declared     |
| kotlinx-collections-immutable | 0.5.2 | 📦 Declared     |
| DataStore                 | 1.2.1     | 📦 Declared     |
| Coroutines                | 1.11.0    | 📦 Declared     |
| AndroidX Activity Compose | 1.13.0    | ✅ Active       |
| AndroidX Lifecycle        | 2.11.0    | ✅ Active       |

> [!TIP]
> When adding a dependency that's already in `gradle/libs.versions.toml`, use
> the existing alias (e.g., `libs.ktor.client.core`). Check the version catalog
> first before adding new entries.

---

## Coding Conventions

1. **Convention plugins over raw build config.** Never configure compileSdk,
   minSdk, or Kotlin targets directly in module `build.gradle.kts` files — use
   the convention plugins.

2. **`api()` for transitive exposure.** Core modules (`:data:core`, `:ui:core`)
   are exposed via `api()` from `:shared` so dependents get them transitively.

3. **Scope annotations on components and bindings.** Always annotate
   `@Component` classes and `@Provides` functions with the appropriate scope.

4. **Interface-based DI composition.** Define shared interfaces in `commonMain`
   and implement platform-specific `@Component` classes per platform source set.

5. **Callable composable pattern.** UI entry points implement interfaces with
   `@Composable operator fun invoke()`.

6. **Gradle optimizations enabled:**
   - Configuration cache
   - Build caching
   - Non-transitive R classes
   - Typesafe project accessors

---

## Planned Architecture — Circuit (MVI)

The version catalog includes [Circuit](https://slackhq.github.io/circuit/)
dependencies suggesting the following planned architecture:

- **Screens** — Define UI contracts
- **Presenters** — Business logic producing state (MVI pattern)
- **UI** — Composable functions consuming state
- **Navigator** — Circuit's navigation system
- **Overlays** — Modal/bottom-sheet content

When Circuit is wired in, follow these integration points:
1. Add Circuit dependencies to the relevant feature module's `build.gradle.kts`
2. Create `Screen` objects, `Presenter` classes, and `Ui` composable factories
3. Register them via kotlin-inject multibinding into a `Circuit` instance
4. Provide `Circuit` at the `@Singleton` scope in the app component

---

## File Reference

| File | Purpose |
|:-----|:--------|
| [`settings.gradle.kts`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/settings.gradle.kts) | Module registration, plugin management |
| [`gradle/libs.versions.toml`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/gradle/libs.versions.toml) | Version catalog — all dependency versions |
| [`shared/build.gradle.kts`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/shared/build.gradle.kts) | Shared KMP module config |
| [`androidApp/build.gradle.kts`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/androidApp/build.gradle.kts) | Android app config |
| [`Singleton.kt`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/data/core/src/commonMain/kotlin/com/nesyou/popli/data/core/scopes/Singleton.kt) | `@Singleton` scope annotation |
| [`ActivityScope.kt`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/data/core/src/commonMain/kotlin/com/nesyou/popli/data/core/scopes/ActivityScope.kt) | `@ActivityScope` scope annotation |
| [`SharedAppComponent.kt`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/shared/src/commonMain/kotlin/com/nesyou/popli/di/SharedAppComponent.kt) | Common app-level DI interface |
| [`SharedUiComponent.kt`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/shared/src/commonMain/kotlin/com/nesyou/popli/di/SharedUiComponent.kt) | Common UI DI interface (AppContent binding) |
| [`AndroidApplicationComponent.kt`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/androidApp/src/main/kotlin/com/nesyou/popli/di/AndroidApplicationComponent.kt) | Android `@Singleton` component |
| [`AndroidActivityUiComponent.kt`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/androidApp/src/main/kotlin/com/nesyou/popli/di/AndroidActivityUiComponent.kt) | Android `@ActivityScope` component |
| [`MainActivity.kt`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/androidApp/src/main/kotlin/com/nesyou/popli/MainActivity.kt) | Android activity entry point |
| [`Popli.kt`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/androidApp/src/main/kotlin/com/nesyou/popli/Popli.kt) | Android Application class |
| [`MainViewController.kt`](file:///Users/younesslagmah/AndroidStudioProjects/Peace_Break/Popli/shared/src/iosMain/kotlin/com/nesyou/popli/MainViewController.kt) | iOS Compose entry point |
