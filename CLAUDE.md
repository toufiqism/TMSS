# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

---

# WORKING STYLE (portable — keep across repos)

### Communication mode

**Always reply in `caveman` mode.** Ultra-compressed prose — drop articles, filler, pleasantries, hedging. Keep full technical accuracy: file paths, line numbers, exact API names, build commands, error codes. Applies to every response regardless of topic. If the `caveman` skill is loaded, invoke it; otherwise apply the style manually. **Code blocks and file contents are exempt** (write code normally).

### Core rules (apply to every task)

1. **Read files first.** Open and inspect the relevant code before proposing or writing changes — never edit blind.
2. **Write a complete solution.** Ship the full change in one pass; no half-finished implementations, TODOs, or stubs for the user to fill in.
3. **Test once.** Run the appropriate verification (`./gradlew app:compileDebugKotlin`, the relevant unit test, or a manual smoke for UI) one time after the change. Don't loop on green builds; don't skip the check entirely.
4. **Always check nulls and handle errors.** Every nullable value is null-checked before use. Every API call, repository result, and user input has explicit error handling — never assume success.
5. **No happy-path-only code.** Never implement only the success path. Every change explicitly handles failure, empty, null, timeout, offline, cancellation, concurrency, and lifecycle/detach edge cases that apply. Before finishing, enumerate the non-happy paths for the code touched and confirm each is handled (early-return guard, error branch, fallback, or user-facing message) — not silently ignored. If a path is intentionally out of scope, say so explicitly.
6. **Never commit or push.** Do not run `git commit`, `git push`, `git tag`, `git merge`, `git rebase`, or any history/remote-modifying git command. Stop at staged/unstaged changes and let the user commit. This holds even if a plan lists a "commit" step — treat it as the user's. Read-only git (`status`, `diff`, `log`, `show`, `branch --list`) is fine.
7. **Match existing conventions.** Prefer the patterns already in the codebase over introducing new ones. If a better pattern exists, propose it explicitly rather than silently mixing paradigms.

### Clarify before acting

**Always ask clarifying questions before doing anything the user asks.** Do not jump into code as soon as a request arrives — confirm scope and intent first, whether it is a feature, bug fix, refactor, or UI change.

**For any non-trivial task, follow this sequence before writing code:**

1. **`/grill-me`** — interview the user relentlessly until every branch of the decision tree is resolved. Runs *before* Plan.
2. **Plan** — outline approach and architectural decisions.
3. **Design** — component structure, data flow, UI layout if applicable.
4. **Requirements** — acceptance criteria (golden path + error/edge cases).
5. **Task breakdown** — discrete implementation steps in order.
6. **Wait for approval** — present the above and pause. Do not execute until the user explicitly approves.

Skip steps 1–6 only for clearly trivial one-liners (typo, single rename, one-line config). Everything else goes through the sequence.

**For feature requests, ask (only the non-obvious ones):**
- Exact user-facing behavior — golden path and each error/edge case?
- Where it lives (which screen; new screen vs. extension of existing).
- Data source — existing endpoint, new endpoint, or local-only?
- Lifecycle/scope — one-shot, polling, persisted across sessions, or per-screen?
- Visual reference — Figma link, mockup, or existing screen to mirror?
- Out-of-scope items the user explicitly does NOT want changed.

**For bug fixes, ask (only the non-obvious ones):**
- Exact reproduction steps and the device/build where observed.
- Expected vs. actual behavior.
- Regression (when did it last work) or long-standing?
- Logs, stack traces, or screenshots if available.
- Acceptable scope — minimal patch vs. root-cause refactor.

Use `AskUserQuestion`, batched into one round when possible. Skip questions whose answers are already in the request, the code, or recent context.

---

# PROJECT-SPECIFIC

## Project Overview

**TMSS** is an Android app (package `com.banglatrac.tmss`). It follows MVVM + Hilt + Clean Architecture (`data` / `domain` / `presentation` / `di` layers).

> The codebase is a fresh scaffold as of 2026-07-17: one feature slice (`TmssItem` list → detail, via `DashboardScreen` / `DetailScreen`), a `GetTmssItemsUseCase`, and a `TmssRepositoryImpl` backed by `TmssApiService`. The API base URL (`TmssApiService.BASE_URL`) is still the placeholder `https://api.example.com/` — update this before real network calls matter. There's no auth/login flow yet, so the token-refresh and session-expiration patterns below are not wired up.

## Build System & Commands

**Build Tool:** Gradle 9.5.0 | **AGP:** 9.3.0 | **Kotlin:** 2.2.10 | **Compile SDK:** 37 | **Target SDK:** 37 | **Min SDK:** 30 | **JDK:** 11

```bash
# Build debug APK
./gradlew assembleDebug --stacktrace

# Build release APK / bundle
./gradlew assembleRelease
./gradlew bundleRelease

# Compile only (fast verification — preferred for the "Test once" rule)
./gradlew app:compileDebugKotlin

# Run all unit tests
./gradlew app:test

# Run a specific test class
./gradlew app:testDebugUnitTest --tests "com.banglatrac.tmss.ExampleUnitTest"

# Lint
./gradlew lint

# Clean
./gradlew clean

# Instrumented tests (device/emulator attached)
./gradlew connectedAndroidTest
```

**Config to note:**
- Base URL: hardcoded constant `TmssApiService.BASE_URL` (not sourced from `gradle.properties`/`BuildConfig` yet) — still the scaffold placeholder value.
- Auth scheme: none implemented yet.
- View Binding: off. Data Binding: off. Compose: on (`buildFeatures.compose = true`).
- JSON: both Gson (`GsonConverterFactory`, wired into `NetworkModule`) and Moshi (dependency + KSP codegen present but unused) are on the classpath — pick one and drop the other before this compounds.

---

# ARCHITECTURE — Recommended Patterns

> Target conventions for this repo. The layered folder structure (`data`/`domain`/`presentation`/`di`) is already in place, but `ApiResult`, `SafeApiCall`, `ResourceProvider`, token refresh, and session-expiration handling below are **not yet implemented** — the current `TmssViewModel`/`TmssRepositoryImpl` use a plain `StateFlow<TmssUiState>` with try/catch via `Flow.catch`, no sealed result type. Apply these patterns going forward as the app grows past its current single-screen scaffold; don't assume they already exist when reading current code.

## Layered Structure (Clean Architecture)

```
com/banglatrac/tmss/
├── core/                     # Base classes and shared utilities (not yet present)
│   ├── ApiResult.kt          # Sealed result type
│   └── SessionExpirationHandler.kt
│
├── data/                     # Data layer
│   ├── local/                # DataStore / Room / prefs wrappers
│   ├── remote/
│   │   ├── TmssApiService.kt  # Retrofit interface
│   │   └── SafeApiCall.kt     # Error-handling wrapper (not yet present)
│   └── repository/           # TmssRepositoryImpl
│
├── domain/                   # UseCases + domain models, framework-free
│   ├── model/
│   ├── repository/
│   └── usecase/
│
├── presentation/            # UI layer (Compose screens + ViewModels)
│   ├── DashboardScreen.kt
│   ├── DetailScreen.kt
│   ├── TmssApp.kt
│   ├── TmssNavigation.kt
│   └── TmssViewModel.kt
│
├── ui/theme/                # Color.kt / Theme.kt / Type.kt
│
└── di/                      # Hilt modules
    ├── NetworkModule.kt
    └── RepositoryModule.kt
```

## Data Flow

```
User Action (Screen)
    ↓
ViewModel (StateFlow state + one-shot Events)
    ↓
Repository (remote + cache)
    ↓
SafeApiCall wrapper (error mapping)
    ↓
ApiService (Retrofit)
    ↓
OkHttp Interceptors (auth/token, logging, connectivity)
    ↓
ApiResult<T> (Success | Error | Logout | Maintenance | Offline)
    ↓
ViewModel updates StateFlow & emits Events
    ↓
Screen collects state with collectAsStateWithLifecycle
    ↓
UI updates reactively
```

## 1. `ApiResult` Sealed Class (Error Handling)

All API calls return `ApiResult<T>`. Adjust the branches to what the backend/app actually needs.

```kotlin
sealed class ApiResult<out T> {
    data class Success<out T>(val response: T) : ApiResult<T>()
    data class Error<out T>(val message: String?, val errorCode: Int? = -10000) : ApiResult<T>()
    data class Loading<out T>(val isLoading: Boolean) : ApiResult<T>()
    data class Logout(val message: String, val code: Int) : ApiResult<Nothing>()
    data class Maintenance(val message: String, val code: Int) : ApiResult<Nothing>()
    data class Offline(val message: String = "No internet connection available") : ApiResult<Nothing>()
}
```

**Always handle every branch** when collecting `ApiResult` in ViewModels — a `when` over a sealed type should be exhaustive with no `else` that silently swallows cases.

## 2. `SafeApiCall` Wrapper

Never inject the raw `ApiService` into repositories. Route through a safe wrapper that:
- Catches HTTP errors and network exceptions.
- Maps `401` → `ApiResult.Logout`, `503` → `ApiResult.Maintenance`, offline → `ApiResult.Offline`.
- Maps other HTTP status codes to `ApiResult.Error`.

```kotlin
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): ApiResult<T> {
    return try {
        val response = call()
        val body = response.body()
        when {
            response.isSuccessful && body != null -> ApiResult.Success(body)
            response.code() == 401 -> ApiResult.Logout("Session expired", 401)
            response.code() == 503 -> ApiResult.Maintenance("Under maintenance", 503)
            else -> ApiResult.Error("HTTP ${response.code()}", response.code())
        }
    } catch (e: java.net.UnknownHostException) {
        ApiResult.Offline()
    } catch (e: java.io.IOException) {
        ApiResult.Error(e.message)
    } catch (e: Exception) {
        ApiResult.Error(e.message)
    }
}
```

## 3. Token Refresh (once auth is added)

Refresh at two levels, with a **dedicated OkHttpClient** (no auth interceptor/authenticator) for the refresh call to avoid infinite loops:
- **Proactive interceptor:** before a request, if the token is expired or near-expiry (e.g. < 5 min), refresh first.
- **Reactive authenticator:** on a `401`, OkHttp's `Authenticator` retries once with a fresh token.

## 4. `ResourceProvider` (Context-Free ViewModels)

ViewModels hold **no `Context`**. Strings come through an interface so ViewModels stay unit-testable without Robolectric.

```kotlin
interface ResourceProvider {
    fun getString(@StringRes resId: Int, vararg args: Any = emptyArray()): String
}

@Singleton
class AndroidResourceProvider @Inject constructor(
    @ApplicationContext private val context: Context
) : ResourceProvider {
    override fun getString(resId: Int, vararg args: Any): String =
        if (args.isEmpty()) context.getString(resId) else context.getString(resId, *args)
}
```

## 5. Session Expiration (once auth is added)

On `ApiResult.Logout`: ViewModel emits `SessionExpired(message)`; the screen collects it and routes to login via a single `SessionExpirationHandler`. Every event sealed class that fronts API calls includes:

```kotlin
data class SessionExpired(val message: String) : YourEvent()
```

## 6. State: StateFlow + one-shot events

```kotlin
// State — single source of truth
private val _uiState = MutableStateFlow<YourUiState>(YourUiState.Loading)
val uiState: StateFlow<YourUiState> = _uiState.asStateFlow()

// One-shot events — Channel avoids replay-to-new-collectors bugs
private val _events = Channel<YourEvent>(Channel.BUFFERED)
val events = _events.receiveAsFlow()
```

Compose collection:
```kotlin
val state by viewModel.uiState.collectAsStateWithLifecycle()
```

`TmssViewModel` today uses a single flat `TmssUiState` data class (`items` / `isLoading` / `error` / `selectedItem`) instead of a sealed `Loading`/`Success`/`Error` hierarchy, and has no event `Channel`. That's fine for the current one-screen scope — move to the sealed-state + events shape once a second independent async flow or one-shot signal (toast, navigation) is needed.

## 7. Offline-First

A connectivity interceptor returns `ApiResult.Offline` when there's no network; repositories fall back to cache. Every read path decides its offline behavior explicitly:

```kotlin
return when (val result = safeApiService.getProfile()) {
    is ApiResult.Success -> {
        localStore.save(result.response)
        result
    }
    is ApiResult.Offline -> {
        val cached = localStore.getProfileOrNull()
        if (cached != null) ApiResult.Success(cached) else result   // no happy-path assumption
    }
    else -> result
}
```

Not implemented yet — `TmssRepositoryImpl` has no local cache today.

---

# UI LAYER — Compose

- Single-Activity (`MainActivity`), Material 3, `NavDisplay`/Navigation 3 (`androidx.navigation3`) for routing via `TmssNavigation.kt`.
- State hoisting; `collectAsStateWithLifecycle` for VM wiring.
- Theme mirrors the design tokens below (colors/type/shape) rather than hardcoded values.
- Per-screen ViewModel scoping via the nav library's ViewModelStore integration.

---

## Testing

**Test root:** `app/src/test/java/com/banglatrac/tmss/`

Stack today: JUnit4 + `kotlinx-coroutines-test` only — **no mocking library is on the classpath yet** (no Mockito/MockK). Add one before writing ViewModel/repository tests that need fakes beyond hand-written test doubles. ViewModels are testable because they take `ResourceProvider` (once introduced), not `Context`.

```kotlin
@Test
fun `emits Error when repository returns failure`() = runTest {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        // arrange mocks → act → advanceUntilIdle() → assert state/events
        Dispatchers.resetMain()
    }
```

Cover both the success branch **and** each failure/offline/logout branch — a ViewModel test that only asserts `Success` is incomplete.

---

## Important Dependencies

| Dependency | Version | Purpose |
|-----------|---------|---------|
| Hilt | 2.60.1 | Dependency injection |
| Retrofit | 2.12.0 | HTTP client |
| OkHttp | 4.10.0 | Interceptors & logging |
| Kotlin Coroutines | 1.10.2 | Async + reactive |
| Navigation 3 (`navigation3-runtime`/`-ui`) | 1.0.1 | Screen navigation |
| Coil | 2.7.0 | Image loading + caching |
| Material Components | 1.13.0 | Design widgets |
| Room | 2.7.0 | Local persistence |
| DataStore Preferences | 1.1.7 | Key-value local storage |
| Moshi | 1.15.2 | JSON (currently unused — see note above) |
| Gson (via `converter-gson`) | 2.12.0 | JSON (currently wired into `NetworkModule`) |
| CameraX (`camera2`/`core`/`lifecycle`/`view`) | 1.5.0 | Camera capture |
| Play Services Location | 21.3.0 | Location |
| Accompanist Permissions | 0.37.3 | Runtime permission handling |

No Firebase, no Timber — logging is not yet centralized.

---

## Memory Leak Mitigations

- **No stored `Context` in ViewModels** — use `ResourceProvider` once introduced.
- **Listener/callback cleanup** — remove camera/location callbacks and animators in `DisposableEffect` (Compose) rather than leaving them attached past composition.
- **Coroutine lifecycle** — `viewModelScope` for ViewModel-owned work; `collectAsStateWithLifecycle()` in Compose so collectors stop when the composable leaves composition.

---

## Common Development Tasks

### Add a new screen

1. `presentation/YourScreen.kt` (Composable).
2. `presentation/YourViewModel.kt` — `@HiltViewModel`.
3. UI state + events:
   ```kotlin
   sealed class YourUiState {
       object Loading : YourUiState()
       data class Success(val data: YourData) : YourUiState()
       data class Error(val message: String) : YourUiState()
   }
   sealed class YourEvent {
       data class ShowToast(val message: String) : YourEvent()
       data class SessionExpired(val message: String) : YourEvent()
   }
   ```
4. Repository in `data/repository/` if it needs data.
5. Wire into `TmssNavigation.kt`; collect state with `collectAsStateWithLifecycle`.

### Add an API endpoint

1. Add the suspend method to `TmssApiService` (`@GET/@POST ...`).
2. Once `SafeApiCall` exists, wrap the call and return `ApiResult<T>` from the repository instead of throwing.
3. Handle `ApiResult.Logout` in the ViewModel and emit `SessionExpired` once auth exists.

---

## Design System

**Colors** (`colors.xml`, `ui/theme/Color.kt`): still the default Android Studio scaffold palette (`purple_200` `#FFBB86FC`, `purple_500` `#FF6200EE`, `purple_700` `#FF3700B3`, `teal_200` `#FF03DAC5`, `teal_700` `#FF018786`) — **not real brand tokens**. Define actual brand colors before treating these as canonical; ask before inventing new ones.
**Typography / spacing / shape:** not yet customized in `ui/theme/Type.kt` / `Theme.kt` — defaults from the Compose Material3 template.

State these concretely once real tokens exist, so Claude reuses them instead of inventing new colors/dimens. Flag any *new* token as a deviation requiring approval.

---

## Version & Release

- **Current Version:** `1.0` (build `1`) — authoritative source is `app/build.gradle.kts`; update this line when it changes.
- **Min / Target / Compile SDK:** 30 / 37 / 37.

---

## Quick Troubleshooting

- **"Method … not mocked"** → `testOptions { unitTests.returnDefaultValues = true }` in `app/build.gradle.kts`.
- **Coroutine tests hang** → call `dispatcher.scheduler.advanceUntilIdle()` after state changes.
- **Session not expiring** → once auth exists, ViewModel must emit `SessionExpired`; screen must invoke `SessionExpirationHandler`.
