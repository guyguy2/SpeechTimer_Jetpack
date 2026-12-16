# AGENTS.md

## Project

Toastmasters speech timer (`:app`, package `com.happypuppy.toastmasterstimer`). Stack: Kotlin, Jetpack Compose + Material 3, Room (v3), DataStore Preferences, Koin, Navigation Compose. `minSdk 31`, `compileSdk 37.1`, `targetSdk 36`, JVM 17. Source root: `app/src/main/java/com/happypuppy/toastmasterstimer`.

## Commands

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest   # PR CI gate
./gradlew testDebugUnitTest                                                    # JVM unit tests only
./gradlew assembleRelease                                                      # R8-minified APK
./gradlew lintRelease bundleRelease -PversionCode=N -PversionName=X.Y.Z        # release AAB
```

- **CI vs. local:** CI uses JDK 21 and compiles `androidTest` without running it. Instrumented tests wipe saved speeches and settings: run on `Pixel_10` only (`adb -s emulator-5556 ...`), never on a physical phone.
- **Font-scale crash recovery:** `TimerTitleFontScaleTest` mutates system `font_scale`; if a run aborts before `@After`, reset with `adb -s emulator-5556 shell settings put system font_scale 1.0`.
- **ATF & pseudolocales:** `ScreenAccessibilityTest` and `TimerAccessibilityTest` run `enableAccessibilityChecks()` with zero allow-list; debug builds enable `isPseudoLocalesEnabled = true` (`res/xml/locales_config.xml`).

## Owner Decision: Foreground-Only Alerts

- No foreground service, no exact alarms, and no notification permission. Cues are only promised while the timer screen is open.
- On return from background/frozen state after crossing a phase, `TimerViewModel.onAppForegrounded` fires one catch-up cue (skipped if a live alert for that phase fired within 2 s).
- `AndroidAlertPlayer` (`alert/AndroidAlertPlayer.kt`) uses `VibrationAttributes.USAGE_ALARM` (API 33+) / alarm `AudioAttributes` with transient audio focus.

## Architecture & Invariants

- **DI & ProGuard (`di/AppModule.kt`, `app/proguard-rules.pro`):**
  - Koin started in `MainApp`. `SpeechTimerViewModel` is Activity-scoped; `TimerViewModel` is scoped to `TimerRoute`'s `NavBackStackEntry`.
  - ProGuard keeps `di.**`, `SpeechTimerViewModel`, `TimerViewModel`, `data.database.**`, `DateConverters`, and `androidx.navigation.**`.
- **Navigation & Splash (`navigation/`, `StartupTheme.kt`):**
  - `NavGraph` in `MainActivity.kt` is wrapped in `SpeechTimerNavigationShell` (`navigation/NavigationShell.kt`).
  - `TimerRoute` (`@Serializable`) passes typed args via `SavedStateHandle`; `toRoute()` cannot be JVM unit-tested because the stub `android.jar` returns `Bundle` defaults (`TimerRouteNavigationTest` verifies it on emulator).
  - `Theme.App.Starting` holds until `StartupTheme` resolves `(themeFlow, dynamicColorEnabledFlow)` (`FIRST_READ_TIMEOUT_MS = 2_000L`, `IOException` fallback).
- **Room v3 (`data/database/Database.kt`):**
  - **Package is `com.happypuppy.toastmasterstimer.data.database.repository`**, not `data.database`. Never move `AppDatabase` out without updating `app/schemas/` (`2.json`, `3.json`) and `proguard-rules.pro` together.
  - Registers `MIGRATION_2_3` and allows destructive fallback **from v1 only**. `DateConverters` lives in `data/repository/DateConverters.kt`.
- **Timer Clock, Restore & Test Pitfall (`ui/screens/TimerViewModel.kt`):**
  - `init` precedence: restored `SavedStateHandle` clock > `TimerRoute` args > `initialThresholds` > `1..2` min default.
  - Elapsed time uses monotonic `SystemClock.elapsedRealtime` (`accumulatedMs` + `startedAtMs`), never tick counting; `TimerTicker` cancels in `pause()`, `reset()`, and `onCleared()`.
  - **Every `TimerViewModel` test using `DelayTimerTicker` must construct VMs via `newVm` and wrap in `runTimerTest`** (see `TimerViewModelEdgeCasesTest`) because `start()` runs an unbounded tick loop until `reset()`/`onCleared()`.
- **Phase Semantics Contract (`ui/screens/TimerFace.kt`, `TimerFaceSemanticsTest`):**
  - Never color-only. Exactly two polite live regions exist: visible `PhaseChip` (icon + label) and the full-size semantics-only node replacing it in speaker-facing mode (paired with a `>= 48.dp` "Show controls" button).
  - Time digits keep `"MM:SS"`, expose one spoken description, and never use a live region. The Paused label row stays laid out (invisible without semantics when running) so buttons do not shift.
  - `TimerScreen` hosts its snackbar in `Scaffold(snackbarHost = ...)` (never under the content overlay) and dynamically updates system bar polarity.
- **Custom Range & Adaptive Layout (`util/CustomSpeechRange.kt`, `ui/layout/AdaptiveLayout.kt`):**
  - Clamp custom ranges via `CustomSpeechRange` (`1 <= start <= 59`, `start < end <= 60`) rather than in UI code.
  - `ExpressiveControls.kt` isolates `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` and wraps at `2.0x` font scale. `AdaptiveLayout` switches presets to a 2x2 grid (`>= 600.dp` or landscape `>= 480.dp`) and Saved Data to a `<= 840.dp` grid (`>= 600.dp`, disabling swipe-to-delete on grid cells).
- **Strings, Build & CI quirks:**
  - `buildConfig` is disabled; `AppVersionInfo` (`util/Utils.kt`) reads `PackageManager`. `SpeechType.label` (`model/SpeechType.kt`) is the stored English Room key; UI uses `labelRes` / `SpeechTypeDisplay.kt`.
  - `StringLiteralGuardTest` allow-list: `backgroundColor`, `aspectRatio`, `progressAnimation`. `.github/workflows/release-internal.yml` is `workflow_dispatch` only (CI generates `app/src/main/play/release-notes/` from commit subjects).

## Release & Emulator Pointer

- **Alias:** `speechtimer` | **Package:** `com.happypuppy.toastmasterstimer` | **Canonical `Pixel_10` port:** `emulator-5556`
- **Local CI/CD & release:** `cd /Users/guy/dev/android/cicd && rex do rex/pipeline.lua app=speechtimer mode=verify` (or `scripts/local-ci.sh --app speechtimer`)
- **Workspace rules & live Play status:** `/Users/guy/dev/android/cicd/AGENTS.md` and `/Users/guy/dev/android/cicd/app-state.md`

## Agent Execution

- Use subagents (`invoke_subagent`, `run_workflow`, `/swarm`) and/or Rex panes running separate `agy` instances (`rex split` / `rex window new ... -- agy -i "..."` or `agy -p "..."`) as needed when parallelism, context isolation, or a live monitorable session makes sense. Skip delegation for trivial edits; isolate concurrent writers via `workspace: "share"` or `git worktree add`, and follow `/Users/guy/dev/android/AGENTS.md` (Section 4) and `android-orchestration`.
- Prompt the user **one decision or action at a time** (multiple choice via `ask_question` when available, with `(Recommended)` first and a brief reason; see `/Users/guy/dev/android/AGENTS.md` Section 5).
- **UI Controls:** Prefer clear, recognizable icons over text labels in buttons, toolbars, and compact controls whenever the meaning is obvious (pair icon-only controls with localized `contentDescription`, tooltips where helpful, and `>= 48.dp` touch targets; keep concise text only when an icon alone would be ambiguous).
