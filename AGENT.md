# AGENT.md — TodoKmp

## Overview
**TodoKmp** is a multi-module Kotlin Multiplatform (KMP) + Compose Multiplatform application targeting **Android** and **iOS** (`iosX64`, `iosArm64`, `iosSimulatorArm64`). It follows **Clean Architecture** with:
- **`:composeApp`**: Host app + offline-first Todo feature using Room KMP persistence and Koin DI.
- **`:weather`**: Standalone, reusable KMP feature module for the Open-Meteo weather forecast API using Ktor Client and Koin DI.

---

## Tech Stack & Key Versions
Defined in `gradle/libs.versions.toml`:
- **Kotlin**: `2.1.21` (with KSP `2.1.21-2.0.1`)
- **Compose Multiplatform**: `1.7.3` (Material 3)
- **Android Gradle Plugin**: `8.7.3` (`compileSdk = 35`, `minSdk = 24`, `targetSdk = 35`, Java `17`)
- **Offline Database (`:composeApp`)**: Room KMP `2.7.1` + `androidx.sqlite:sqlite-bundled` `2.5.1`
- **Networking & JSON (`:weather`)**: Ktor Client `3.0.3` (`ktor-client-okhttp` on Android, `ktor-client-darwin` on iOS) + `kotlinx-serialization-json` `1.7.3`
- **Dependency Injection**: Koin `4.0.0` (`koin-core`, `koin-compose`, `koin-compose-viewmodel`)
- **Async & Time**: `kotlinx-coroutines` `1.9.0`, `kotlinx-datetime` `0.6.1`, `lifecycle-viewmodel-compose` `2.8.4`
- **Testing**: `kotlin-test`, `kotlinx-coroutines-test`, `compose.uiTest`, `androidx.test:runner` `1.6.2`, `androidx.compose.ui:ui-test-manifest` `1.7.6`

---

## Project Structure

```text
TODO-KMP/
├── settings.gradle.kts                # Includes :composeApp and :weather
├── gradle/libs.versions.toml          # Centralized versions & dependencies
├── composeApp/
│   ├── build.gradle.kts               # App module (Android, iOS), depends on projects.weather
│   ├── schemas/                       # Room exported database schemas
│   └── src/
│       ├── commonMain/kotlin/com/todokmp/app/
│       │   ├── App.kt                 # KoinApplication(appModule, weatherModule) + navigation
│       │   ├── di/
│       │   │   └── AppModule.kt       # Koin DI module for Todo DB, repo, use cases, ViewModel
│       │   ├── domain/                # Pure Kotlin business layer (no Room/Compose)
│       │   │   ├── model/             # TodoItem
│       │   │   ├── repository/        # TodoRepository interface
│       │   │   └── usecase/           # ObserveTodosUseCase, AddTodoUseCase, ToggleTodoUseCase,
│       │   │                          # DeleteTodoUseCase, DeleteCompletedTodosUseCase
│       │   ├── data/                  # Room KMP local persistence & repository impl
│       │   │   ├── local/             # TodoEntity, TodoDao, TodoDatabase, TodoDatabaseFactory (expect)
│       │   │   ├── mapper/            # TodoMapper
│       │   │   └── repository/        # OfflineTodoRepository
│       │   └── presentation/todo/     # TodoScreen, TodoViewModel, TodoUiState
│       ├── androidMain/               # MainActivity, TodoDatabaseFactory.android.kt, AndroidManifest.xml
│       ├── iosMain/                   # MainViewController, TodoDatabaseFactory.ios.kt
│       ├── commonTest/                # Unit tests (TodoViewModelTest)
│       ├── androidInstrumentedTest/   # Android Compose UI tests (TodoScreenAndroidUiTest)
│       └── iosTest/                   # iOS Compose UI tests (TodoScreenUiTest)
├── weather/
│   ├── build.gradle.kts               # Reusable KMP library module (com.todokmp.weather)
│   └── src/
│       ├── commonMain/kotlin/com/todokmp/weather/
│       │   ├── di/WeatherModule.kt    # Koin weatherModule (HttpClient, API, repo, use case, VM)
│       │   ├── domain/                # WeatherForecast, WeatherRepository, GetWeatherForecastUseCase
│       │   ├── data/                  # OpenMeteoResponseDto, HttpClientFactory, WeatherApiService,
│       │   │                          # WeatherMapper, RemoteWeatherRepository
│       │   └── presentation/          # WeatherRoute, WeatherScreen, WeatherViewModel, WeatherUiState
│       └── commonTest/                # Unit tests (WeatherFeatureTest)
└── iosApp/
    ├── Configuration/Config.xcconfig
    ├── iosApp/                        # iOSApp.swift, ContentView.swift, Info.plist
    └── iosApp.xcodeproj/              # Xcode project & iosApp.xcscheme (links ComposeApp.framework)
```

---

## Architecture Rules for Agents
1. **Strict Clean Architecture boundaries**:
   - `domain/` in both `:composeApp` and `:weather` must remain pure Kotlin (`kotlinx.coroutines.flow`, `kotlinx.datetime` allowed; **never** import Room, Ktor, Android, or Compose).
   - `presentation/` ViewModels must depend only on `domain/usecase/*` and `domain/model/*`, never directly on `TodoDao`, `WeatherApiService`, or repository implementations.
   - `data/` owns DTOs, Room entities, mappers, and repository implementations.
2. **Keep `:weather` self-contained**:
   - `:weather` must never depend on `:composeApp` or Room so it can be dropped into any KMP project. Host apps wire it by including `weatherModule` in Koin and rendering `WeatherRoute(onBack = ...)`.
3. **KMP-only dependencies in `commonMain`**:
   - Do **not** add JVM/Android-only libraries (e.g., Retrofit, Dagger/Hilt, `java.io.File`, `android.content.Context`) to `commonMain`.
   - Use `expect`/`actual` for platform-specific wiring (see `TodoDatabaseFactory`).
4. **Dependency Injection (Koin)**:
   - Register Todo bindings in `composeApp/.../di/AppModule.kt` and Weather bindings in `weather/.../di/WeatherModule.kt`.
5. **Room KMP + KSP (`:composeApp`)**:
   - `composeApp/build.gradle.kts` configures KSP for `kspAndroid`, `kspIosSimulatorArm64`, `kspIosX64`, and `kspIosArm64`. Keep all four when modifying Room entities or DAOs.
   - If you change `@Entity` schemas, increment the `@Database(version = ...)` and provide a migration or fallback strategy.
6. **Android Permissions**:
   - `composeApp/src/androidMain/AndroidManifest.xml` includes `android.permission.INTERNET` for Open-Meteo API calls.

---

## Common Commands

### Run Unit Tests (`:weather` & `:composeApp`) & Build Android Debug APK
```bash
./gradlew :weather:testDebugUnitTest :composeApp:testDebugUnitTest :composeApp:assembleDebug --no-daemon --no-configuration-cache
```

### Run Android Compose UI Tests (on connected emulator/device)
```bash
./gradlew :composeApp:connectedDebugAndroidTest --no-daemon --no-configuration-cache
```

### Compile iOS Kotlin/Native Frameworks & iOS Tests
```bash
./gradlew :weather:compileKotlinIosSimulatorArm64 :composeApp:compileKotlinIosSimulatorArm64 :composeApp:compileTestKotlinIosSimulatorArm64 --no-daemon --no-configuration-cache
```

### Build iOS App via Xcode
```bash
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator -configuration Debug -destination "generic/platform=iOS Simulator" build CODE_SIGN_ALLOWED=NO
```

### Test Reports
- Compose UI (Instrumented) Test Report: `composeApp/build/reports/androidTests/connected/debug/index.html`
- `:composeApp` Unit Test Report: `composeApp/build/reports/tests/testDebugUnitTest/index.html`
- `:weather` Unit Test Report: `weather/build/reports/tests/testDebugUnitTest/index.html`

### Install & Launch on Android Emulator
```bash
adb install -t composeApp/build/outputs/apk/debug/composeApp-debug.apk
adb shell am start -n com.todokmp.app/.MainActivity
```

### Run Android APK Without Emulator (`apksim`, Apple Silicon macOS)
```bash
ANDROID_CLI_APKSIM=1 /Users/ravi/.local/bin/android apksim -- /Users/ravi/Desktop/TODO-KMP/composeApp/build/outputs/apk/debug/composeApp-debug.apk
```
