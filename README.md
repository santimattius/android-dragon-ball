# Dragon Ball Android Application

![Android](https://img.shields.io/badge/Platform-Android-brightgreen.svg)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-orange.svg)
![Build](https://github.com/santimattius/android-dragon-ball/actions/workflows/android.yml/badge.svg)

A modern Android application showcasing characters from the Dragon Ball series. This project serves as a reference for building robust, maintainable, and testable Android apps using the latest industry standards and tools.

## 🚀 Overview

The application fetches data from the [Dragon Ball API](https://dragonball-api.com) and presents it through a clean, responsive interface. It follows a modular architecture and emphasizes clean code principles.

### Key Features
- **Character Exploration**: Browse a comprehensive list of Dragon Ball characters.
- **Detailed Insights**: View in-depth information about individual characters.
- **Offline Support**: Robust data handling with reactive components.
- **Modern UI**: Fully built with Jetpack Compose following Material Design 3 guidelines.

## 🛠 Tech Stack & Architecture

This project leverages the following modern Android development tools and patterns:

- **Architecture**: MVVM (Model-View-ViewModel) with a Clean Architecture approach.
- **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) for a fully declarative UI.
- **DI**: [Koin](https://insert-koin.io/) for lightweight and pragmatic dependency injection.
- **Networking**: [Retrofit](https://square.github.io/retrofit/) for type-safe API communication.
- **Serialization**: [Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization) for efficient JSON parsing.
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/) for asynchronous image loading.
- **Async & Streams**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) and [Flow](https://kotlinlang.org/docs/flow.html) for reactive programming.
- **Navigation**: [Jetpack Navigation Compose](https://developer.android.com/jetpack/compose/navigation) for seamless screen transitions.

## 🏗 Project Structure

```text
app/src/main/java/com/santimattius/basic/skeleton/
├── core/          # Core data models and networking logic
├── di/            # Dependency Injection modules (Koin)
├── ui/            # UI layer (Compose screens, components, theme)
│   ├── screens/   # Individual feature screens (Home, Detail)
│   ├── component/ # Reusable UI components
│   └── navigation/# Navigation graph definitions
└── MainActivity.kt# Entry point activity
```

## ⚙️ Setup & Installation

1. **Clone the repository**:
   ```shell
   git clone https://github.com/santimattius/android-dragon-ball.git
   ```
2. **Configure API Access**:
   Create a `local.properties` file in the root directory and add your API configuration (if required by the API provider):
   ```properties
   apiKey="YOUR_API_KEY"
   ```
3. **Build the project**:
   Open in Android Studio and sync with Gradle.

## 🧪 Testing & Quality

High code quality is maintained through a comprehensive suite of tests and analysis tools.

### Running Tests
Execute all unit tests via Gradle:
```shell
./gradlew test
```

### Code Analysis (Detekt)
Run static code analysis to ensure adherence to Kotlin coding standards:
```shell
./gradlew :app:detekt
```

### Test Coverage
Generate coverage reports for your builds:
- **Debug**: `./gradlew :app:testDebugUnitTestCoverage`
- **Release**: `./gradlew :app:testReleaseUnitTestCoverage`

## 📈 Compose performance series — Part 1: measuring scroll

Companion code for measuring scroll performance of the Home character grid with Macrobenchmark.

- **`benchmark` build type** (`:app`): release-like (minified, non-debuggable, `<profileable>`), signed with the debug key, and ProfileInstaller (>= 1.3) included.
- **Local fixture**: the `benchmark` variant reads 200 characters from `app/src/benchmark/assets/characters.json` and loads locally generated WebP images from `file:///android_asset/characters/`, so no network is involved. Regenerate both deterministically with `python3 scripts/generate_benchmark_fixture.py` (requires Pillow). The list is long enough that three scroll gestures never reach the end.
- **Test tags**: the Home `Scaffold` exposes `testTagsAsResourceId`, and the `LazyVerticalGrid` is tagged `character_grid`, which the benchmark uses to find the grid.
- **Benchmark**: `:macrobenchmark` → `CharacterGridScrollBenchmark.scrollCharacterGrid` (`FrameTimingMetric`, `CompilationMode.Full()`, 10 iterations).

Run it on a **physical device** (emulators give unreliable frame timings; API 31+ is needed for `frameOverrunMs`, API 34+ recommended):
```shell
./gradlew :macrobenchmark:connectedBenchmarkAndroidTest \
  -P android.testInstrumentationRunnerArguments.class=com.santimattius.macrobenchmark.CharacterGridScrollBenchmark
# or, equivalently for the only enabled variant:
./gradlew :macrobenchmark:connectedCheck \
  -P android.testInstrumentationRunnerArguments.class=com.santimattius.macrobenchmark.CharacterGridScrollBenchmark
```
Outputs (JSON results and traces) land in `macrobenchmark/build/outputs/connected_android_test_additional_output/`.

**Baseline results** (commit `891dfcf`, moto g05, Android 15 / API 35, adaptive 60/90 Hz display, `benchmark` variant, `CompilationMode.Full()`, 3 independent runs × 10 iterations, ~1,330 frames per run):

| Run | frameDurationCpuMs P50 / P90 / P95 / P99 | frameOverrunMs P50 / P90 / P95 / P99 | Frames with overrun > 0 |
|-----|------------------------------------------|--------------------------------------|-------------------------|
| 1 | 4.5 / 6.2 / 7.6 / 10.3 | -9.9 / -8.2 / -7.1 / -4.2 | 0 / 1330 |
| 2 | 4.5 / 6.5 / 7.7 / 9.9 | -9.9 / -8.2 / -6.9 / -4.8 | 1 / 1332 |
| 3 | 4.5 / 6.3 / 7.9 / 11.1 | -9.9 / -8.1 / -6.7 / -4.0 | 3 / 1337 |

Run-to-run spread at P99 `frameDurationCpuMs` is about 1.2 ms; treat smaller differences as inconclusive. These numbers describe this device and these conditions only.

Same code and protocol on a **Pixel 6a** (Android 16 / API 36, display fixed at 60 Hz, portrait, ~78 frames per iteration vs ~133 on the moto g05):

| Run | frameDurationCpuMs P50 / P90 / P95 / P99 | frameOverrunMs P50 / P90 / P95 / P99 | Frames with overrun > 0 |
|-----|------------------------------------------|--------------------------------------|-------------------------|
| 1 | 5.6 / 8.4 / 9.7 / 12.7 | -9.1 / -5.2 / -4.1 / -2.6 | 5 / 777 |
| 2 | 5.3 / 7.9 / 8.9 / 12.9 | -9.4 / -6.4 / -4.6 / -2.4 | 4 / 794 |
| 3 | 5.3 / 8.1 / 8.8 / 14.0 | -9.5 / -5.7 / -4.1 / -1.5 | 6 / 799 |

The two devices are not directly comparable: resolution (1080×2400 vs 720×1604), effective refresh rate (the moto's frame count suggests it scrolled at 90 Hz), Android version and CPU clock state (`cpuLocked` true on the moto, false on the 6a) all differ.

## 🔎 Compose performance series — Part 2: recomposition tracing

Diagnose *why* the Home grid recomposes while scrolling, without touching the measured variant.

- **`diagnostic` build type** (`:app`): a twin of `benchmark` (release-like, minified, non-debuggable, `<profileable>`, same local fixture) that adds `androidx.compose.runtime:runtime-tracing` (from Compose BOM `2026.11.01`, runtime-tracing `1.13.0`). The `benchmark` variant does **not** include it.
- **Never measure with it**: recomposition tracing records state reads and writes and has a higher overhead than system tracing. Use it to explain recompositions, then measure again with the `benchmark` variant.
- Both variants share the application id `com.santimattius.koin.skeleton`, so installing one replaces the other.

Capture a trace on a device running API 29 or newer, with Python 3.10+ and `adb` on your `PATH`, using the official [`record_recomposition_trace.py`](https://github.com/android/performance-samples/tree/main/RecompositionTracing) script:

```shell
./gradlew :app:installDiagnostic
adb shell am start -n com.santimattius.koin.skeleton/com.santimattius.basic.skeleton.MainActivity
# scroll the grid while the script records for 10 seconds
./record_recomposition_trace.py -p com.santimattius.koin.skeleton -t 10
```

The script writes `com.santimattius.koin.skeleton-recompose-<timestamp>.zip`; open it in [ui.perfetto.dev](https://ui.perfetto.dev). Selecting a state write shows the call stack that changed the state and a flow arrow to the recomposition it caused. If the trace has no Compose events, check that animations are enabled on the device.

## 🔗 Deep Links

Character details can be opened with either supported URI:

- `dragonball://characters/{id}`
- `https://dragonball.santimattius.com/characters/{id}`

Both links create a synthetic back stack containing Home followed by the requested character detail. Test them with ADB:

```shell
adb shell am start -W -a android.intent.action.VIEW -d "dragonball://characters/42" com.santimattius.koin.skeleton
adb shell am start -W -a android.intent.action.VIEW -d "https://dragonball.santimattius.com/characters/42" com.santimattius.koin.skeleton
```

The HTTPS link is intentionally unverified for now and must be enabled or opened manually; no Digital Asset Links certificate association is required.

## 📚 Libraries Used in Testing
- **[Mockk](https://mockk.io/)**: For powerful and idiomatic mocking in Kotlin.
- **[MockWebServer](https://github.com/square/okhttp/tree/master/mockwebserver)**: For hermetic network testing.
- **[Turbine](https://github.com/cashapp/turbine)**: For testing Coroutine Flows.

---
Developed with ❤️ by [Santiago Mattiauda](https://github.com/santimattius)
