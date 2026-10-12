---
name: popli
description: >-
  Comprehensive guide for working on the Popli Kotlin Multiplatform (KMP) project.
  Covers architecture, module structure, conventions, dependency injection, navigation,
  build system, and patterns for adding new features. Activate this skill when making
  changes to any part of the Popli codebase.
---

# Popli — Project Skill Guide

Popli is a **Kotlin Multiplatform (KMP)** application targeting **Android** and **iOS**,
built with **Compose Multiplatform** for shared UI, **Circuit** for navigation & presentation,
and **kotlin-inject** for compile-time dependency injection.

- **Package root**: `com.nesyou.popli`
- **Application ID**: `com.nesyou.popli`
- **Min SDK**: 24 · **Target/Compile SDK**: 37
- **Kotlin**: 2.4.21 · **Compose Multiplatform**: 1.12.1 · **AGP**: 9.4.1

--------------------------------------------------------------------------------

## Module Structure

```
Popli/
├── androidApp/          # Android application entry point (Activity, Application, Android DI)
├── iosApp/              # iOS application entry point (SwiftUI wrapper)
├── shared/              # Shared KMP module — app wiring, DI graph, Circuit setup
│   ├── commonMain/      #   Shared DI components, AppContent, navigation utils
│   ├── androidMain/     #   Android-specific expect/actual implementations
│   └── iosMain/         #   iOS-specific expect/actual implementations & DI
├── data/
│   └── core/            # Data layer core — DI scopes (Singleton, ActivityScope)
├── ui/
│   ├── navigation/      # Screen definitions (AppScreen sealed hierarchy)
│   ├── core/            # Shared UI foundation — Compose, Circuit, resources
│   └── auth/            # Auth feature module
│   └── resources/       # Contain all app resources
└── gradle/
    ├── build-logic/     # Convention plugins (com.nesyou.kmp, com.nesyou.compose, etc.)
    └── libs.versions.toml
```

### Module Dependency Graph

```
androidApp → shared
shared     → data:core, ui:core, ui:auth
ui:auth    → ui:core, data:core
ui:core    → ui:navigation
```

> **Rule**: Feature UI modules (`ui:auth`, `ui:home`, etc.) depend on `ui:core` and `data:core`.
> They NEVER depend on `shared` or `androidApp`. The `shared` module aggregates all feature modules.

--------------------------------------------------------------------------------

## Tech Stack & Key Libraries

| Category       | Library                          | Version | Usage                                      |
|:---------------|:---------------------------------|:--------|:-------------------------------------------|
| UI Framework   | Compose Multiplatform            | 1.12.1  | Shared declarative UI for Android & iOS    |
| Material       | Material 3                       | 1.11.0  | Design system components                   |
| Navigation     | Circuit (Slack)                  | 0.39.0  | Screen navigation, presenters, UI factories|
| DI             | kotlin-inject                    | 0.9.0   | Compile-time DI via KSP annotation proc.   |
| Serialization  | kotlinx.serialization            | 1.11.0  | Screen state serialization, JSON           |
| Networking     | Ktor                             | 3.6.0   | HTTP client (OkHttp on Android, Darwin iOS)|
| Image Loading  | Coil 3                           | 3.6.3   | Compose image loading with Ktor network    |
| Collections    | kotlinx-collections-immutable    | 0.5.2   | Immutable collections for Compose stability|
| DataStore      | AndroidX DataStore               | 1.2.1   | Persistent key-value storage               |
| Build          | KSP                              | 2.3.9   | Kotlin Symbol Processing for kotlin-inject |

--------------------------------------------------------------------------------

## Architecture: Circuit Pattern (MVI-like)

Popli follows the **Slack Circuit** architecture pattern. Each feature screen has three components:

### 1. Screen Definition (`ui:navigation`)

All screens are defined as `@Serializable` data objects/classes implementing `AppScreen`:

```kotlin
// ui/navigation/src/commonMain/.../Screens.kt
@Serializable
data object WelcomeScreen : AppScreen
```

`AppScreen` is a `@Serializable sealed interface` extending Circuit's `Screen`.

### 2. Presenter (`ui:<feature>`)

Presenters produce state and handle events:

```kotlin
@Inject
class WelcomePresenter(
    @Assisted val navigator: Navigator,
) : Presenter<WelcomeState> {

    @Composable
    override fun present(): WelcomeState {
        return WelcomeState { event ->
            // handle events
        }
    }
}
```

A companion `PresenterFactory` maps `Screen → Presenter`:

```kotlin
@Inject
class WelcomePresenterFactory(
    private val welcomePresenter: (Navigator) -> WelcomePresenter,
) : Presenter.Factory { ... }
```

### 3. UI Composable (`ui:<feature>`)

UI factories map `Screen → Composable`:

```kotlin
@Inject
class WelcomeUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is WelcomeScreen -> ui<WelcomeState> { state, modifier ->
            WelcomeUi(state = state, modifier = modifier)
        }
        else -> null
    }
}

@Composable
fun WelcomeUi(state: WelcomeState, modifier: Modifier = Modifier) { ... }
```

### 4. State & Events

State classes are `@Stable data class` implementing `CircuitUiState`.
Event hierarchies are `@Immutable sealed interface` implementing `CircuitUiEvent`:

```kotlin
@Stable
data class WelcomeState(
    val eventSink: (WelcomeEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface WelcomeEvent : CircuitUiEvent
```

--------------------------------------------------------------------------------

## Dependency Injection (kotlin-inject)

### Scopes

- **`@Singleton`** — Application-level scope (one instance per app lifecycle)
- **`@ActivityScope`** — Activity/screen-level scope (one instance per activity)

Both defined in `data:core` → `com.nesyou.popli.data.core.scopes`.

### Component Hierarchy

```
SharedAppComponent (interface)
├── AndroidApplicationComponent (@Singleton, @Component)     ← Android
│   └── AndroidActivityUiComponent (@ActivityScope, @Component)
│       extends SharedUiComponent
└── IosAppComponent (@Singleton, @Component)                 ← iOS
    └── IosActivityUiComponent (@ActivityScope, @Component)
        extends SharedUiComponent, IOSUiComponent
```

**`SharedUiComponent`** (interface) aggregates all feature DI interfaces (e.g., `UiAuthComponent`)
and provides the Circuit configuration + `AppContent` binding.

### Feature DI Pattern

Each feature module exposes a DI interface that provides its factories into multi-bound sets:

```kotlin
interface UiAuthComponent {
    @Provides @IntoSet @ActivityScope
    fun providesWelcomeUiFactory(impl: WelcomeUiFactory): Ui.Factory = impl

    @Provides @IntoSet @ActivityScope
    fun providesWelcomePresenterFactory(impl: WelcomePresenterFactory): Presenter.Factory = impl
}
```

`SharedUiComponent` extends all feature DI interfaces to compose the full graph.

### KSP Configuration

kotlin-inject uses KSP. The `addKspDependencyForAllTargets()` utility in the build-logic
automatically adds the KSP compiler for all KMP targets (android, iosArm64, iosSimulatorArm64).

```kotlin
// In shared/build.gradle.kts
addKspDependencyForAllTargets(libs.kotlininject.compiler)

ksp {
    arg("me.tatarka.inject.generateCompanionExtensions", "true")
}
```

This generates `create()` extension functions on companion objects of `@Component` classes.

--------------------------------------------------------------------------------

## Build System — Convention Plugins

Custom Gradle convention plugins in `gradle/build-logic/conventions/`:

| Plugin ID              | Class                                    | Purpose                                        |
|:-----------------------|:-----------------------------------------|:-----------------------------------------------|
| `com.nesyou.kmp`       | `KotlinMultiplatformConventionPlugin`    | KMP setup: iOS targets, framework config, Java |
| `com.nesyou.kmp.library` | `KotlinMultiplatformLibraryPlugin`     | Android KMP library target config              |
| `com.nesyou.android.app` | `AndroidApplicationConventionPlugin`   | Android application config (SDK, Java 17)      |
| `com.nesyou.compose`  | `ComposeConventionPlugin`                | Compose Multiplatform + compiler config        |

### Kotlin DSL Extension on Build Files

Modules use a `kotlin { android { namespace = "..." } }` block within the KMP extension
to configure the Android namespace. This is the new AGP KMP library syntax
(`com.android.kotlin.multiplatform.library`).

### Compose Compiler Config

The `ComposeConventionPlugin` enables:
- `includeSourceInformation = true`
- Stability configuration via `compose-stability.conf` at the project root

### Version Catalog

All dependency versions are centralized in `gradle/libs.versions.toml`. Always use
catalog references (`libs.xxx`) instead of hardcoded version strings.

--------------------------------------------------------------------------------

## How to Add a New Feature Screen

Follow this checklist when adding a new screen/feature:

### Step 1: Define the Screen (`ui:navigation`)

```kotlin
// ui/navigation/src/commonMain/.../Screens.kt
@Serializable
data object MyNewScreen : AppScreen

// OR with parameters:
@Serializable
data class MyDetailScreen(val id: String) : AppScreen
```

### Step 2: Create the Feature Module (if new)

If the feature needs its own module (e.g., `ui:myfeature`):

1. Create directory `ui/myfeature/`
2. Create `ui/myfeature/build.gradle.kts`:
   ```kotlin
   plugins {
       id("com.nesyou.kmp")
       id("com.nesyou.kmp.library")
       id("com.nesyou.compose")
   }

   kotlin {
       android {
           namespace = "com.nesyou.popli.ui.myfeature"
       }

       sourceSets {
           commonMain {
               dependencies {
                   implementation(projects.ui.core)
                   implementation(projects.data.core)
               }
           }
       }
   }
   ```
3. Add to `settings.gradle.kts`:
   ```kotlin
   include(":ui:myfeature")
   ```
4. Add dependency in `shared/build.gradle.kts`:
   ```kotlin
   api(projects.ui.myfeature)
   ```

### Step 3: Create State & Events

```kotlin
// ui/myfeature/src/commonMain/.../MyNewState.kt
@Stable
data class MyNewState(
    // state fields...
    val eventSink: (MyNewEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface MyNewEvent : CircuitUiEvent {
    data object OnClick : MyNewEvent
}
```

### Step 4: Create the Presenter

```kotlin
@Inject
class MyNewPresenter(
    @Assisted val navigator: Navigator,
    // inject dependencies here
) : Presenter<MyNewState> {

    @Composable
    override fun present(): MyNewState {
        return MyNewState { event ->
            when (event) {
                is MyNewEvent.OnClick -> { /* handle */ }
            }
        }
    }
}

@Inject
class MyNewPresenterFactory(
    private val myNewPresenter: (Navigator) -> MyNewPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        when (screen) {
            is MyNewScreen -> myNewPresenter(navigator)
            else -> null
        }
}
```

### Step 5: Create the UI

```kotlin
@Inject
class MyNewUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is MyNewScreen -> ui<MyNewState> { state, modifier ->
            MyNewUi(state = state, modifier = modifier)
        }
        else -> null
    }
}

@Composable
fun MyNewUi(state: MyNewState, modifier: Modifier = Modifier) {
    // Compose UI here
}
```

### Step 6: Register in DI

Create a DI interface in the feature module:

```kotlin
interface UiMyFeatureComponent {
    @Provides @IntoSet @ActivityScope
    fun providesMyNewUiFactory(impl: MyNewUiFactory): Ui.Factory = impl

    @Provides @IntoSet @ActivityScope
    fun providesMyNewPresenterFactory(impl: MyNewPresenterFactory): Presenter.Factory = impl
}
```

Then extend `SharedUiComponent` with the new interface:

```kotlin
// shared/src/commonMain/.../SharedUiComponent.kt
interface SharedUiComponent : UiAuthComponent, UiMyFeatureComponent {
    // ...
}
```

### Step 7: Navigate

From any Presenter, use `navigator.goTo(MyNewScreen)` to navigate.

--------------------------------------------------------------------------------

## Platform Entry Points

### Android

- **Application**: `Popli` (`android:name=".Popli"`) — creates `AndroidApplicationComponent`
- **Activity**: `MainActivity` — creates `AndroidActivityUiComponent` and calls `component.appContent()`
- Edge-to-edge is enabled via `enableEdgeToEdge()`

### iOS

- **SwiftUI**: `iOSApp.swift` → `ContentView.swift` → `ComposeView` (UIViewControllerRepresentable)
- **Kotlin**: `MainViewController.kt` → `ComposeUIViewController { }`
- DI: `IosAppComponent` → `IosActivityUiComponent`
- iOS framework name: `Shared` (static framework)

--------------------------------------------------------------------------------

## Coding Conventions

1. **Use `@Stable` for state classes**, `@Immutable` for event sealed interfaces
2. **Always pass `eventSink: (Event) -> Unit`** as the last property in state classes
3. **Use `@Assisted` for Navigator** injection in Presenters
4. **Factory pattern**: Every Presenter and UI needs a companion Factory class annotated with `@Inject`
5. **Multi-binding**: Feature factories are contributed to `Set<Ui.Factory>` and `Set<Presenter.Factory>` via `@IntoSet`
6. **Namespace convention**: `com.nesyou.popli.<layer>.<feature>` (e.g., `com.nesyou.popli.ui.auth`)
7. **Android namespace**: Set via `kotlin { android { namespace = "..." } }` in build files
8. **No hardcoded versions**: Always use `libs.versions.toml` references
9. **Java 17**: Required for both Kotlin JVM target and Android compile options
10. **Compose stability**: Configure in `compose-stability.conf` at project root
11. **Usability**: Always separate the screen/components to multi usable components/composables and put them in components directory in parent directory and mark them as internal if they will be used only within the current feature module or put them in ui:core if they gonna be used within multiple features/modules 
12. **Theme**: Always use MaterialTheme colors, shapes and typography  
13. **Best Practice**: Best to use Surface/Card instead of Box for cards and always use Material3 best practices. Never pass Painter to components pass DrawableResource instead
14. **Resources**: For the UI always extract resources and strings to ui:resources and access them using com.nesyou.popli.resources.Res
15. **Comments**: No need for comments

--------------------------------------------------------------------------------

## Common Commands

```bash
# Build Android debug APK
./gradlew :androidApp:assembleDebug

# Run all checks
./gradlew check

# Build iOS framework
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64

# Clean build
./gradlew clean

# iOS app: Open iosApp/ in Xcode and run from there
```
