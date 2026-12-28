# KMP-Todo

An offline-first **Kotlin Multiplatform (KMP) + Compose Multiplatform** Todo & Weather application targeting **Android** and **iOS**, structured with **Clean Architecture** and **Koin** dependency injection.

## Features
- **Offline Todo Management (`:composeApp`)**
  - Add tasks with a title and optional notes
  - Toggle task completion status
  - Delete individual tasks or clear all completed tasks
  - Persists locally offline using **Room KMP** (`BundledSQLiteDriver`) and reactive **Kotlin Flows**
- **Weather Forecast (`:weather` reusable module)**
  - Fetches current weather and hourly forecast (temperature, humidity, wind speed) from the [Open-Meteo API](https://open-meteo.com/) using **Ktor Client**
  - Packaged as a standalone KMP module (`:weather`) that can be dropped into other KMP projects

## Tech Stack
- **Language**: Kotlin `2.1.21` (KSP `2.1.21-2.0.1`)
- **UI**: Compose Multiplatform `1.7.3` (Material 3)
- **Local Database**: Room KMP `2.7.1` + `androidx.sqlite:sqlite-bundled` `2.5.1`
- **Networking & Serialization**: Ktor Client `3.0.3` (`okhttp` on Android, `darwin` on iOS) + `kotlinx-serialization-json` `1.7.3`
- **Dependency Injection**: Koin `4.0.0` (`koin-core`, `koin-compose`, `koin-compose-viewmodel`)
- **Async & Date/Time**: `kotlinx-coroutines` `1.9.0`, `kotlinx-datetime` `0.6.1`, `lifecycle-viewmodel-compose` `2.8.4`
- **Testing**: `kotlin-test`, `kotlinx-coroutines-test`, `compose.uiTest`

## Project Structure

```text
TODO-KMP/
├── composeApp/                     # Host app (Android & iOS) + Todo feature
│   └── src/
│       ├── commonMain/kotlin/com/todokmp/app/
│       │   ├── App.kt              # KoinApplication root + screen navigation
│       │   ├── di/AppModule.kt     # Koin module for Todo DB, repo, use cases, ViewModel
│       │   ├── domain/             # TodoItem, TodoRepository, use cases
│       │   ├── data/               # Room KMP entity/DAO/DB, mapper, OfflineTodoRepository
│       │   └── presentation/todo/  # TodoScreen, TodoViewModel, TodoUiState
│       ├── androidMain/            # MainActivity, AndroidManifest, TodoDatabaseFactory
│       ├── iosMain/                # MainViewController, TodoDatabaseFactory
│       ├── commonTest/             # TodoViewModelTest
│       ├── androidInstrumentedTest/# TodoScreenAndroidUiTest (Compose UI tests)
│       └── iosTest/                # TodoScreenUiTest
├── weather/                        # Standalone reusable KMP Weather module
│   └── src/
│       ├── commonMain/kotlin/com/todokmp/weather/
│       │   ├── di/WeatherModule.kt # Koin weatherModule
│       │   ├── domain/             # WeatherForecast, WeatherRepository, GetWeatherForecastUseCase
│       │   ├── data/               # Ktor WeatherApiService, DTOs, mapper, RemoteWeatherRepository
│       │   └── presentation/       # WeatherRoute, WeatherScreen, WeatherViewModel, WeatherUiState
│       └── commonTest/             # WeatherFeatureTest
└── iosApp/                         # Xcode project & SwiftUI entry point
```

## Getting Started

### Prerequisites
- JDK 17+
- Android Studio (with Kotlin Multiplatform plugin) and Android SDK (`compileSdk 35`, `minSdk 24`)
- Xcode (for building/running iOS on macOS)

### Run on Android
1. Open the repository in Android Studio and sync Gradle.
2. Select the `composeApp` run configuration and an Android emulator/device, then click **Run**, or build via CLI:
   ```bash
   ./gradlew :composeApp:assembleDebug
   ```

### Run on iOS Simulator
1. Select the `iosApp` run configuration in Android Studio (or open `iosApp/iosApp.xcodeproj` in Xcode).
2. Choose an iOS Simulator and click **Run** (`⌘R` in Xcode), or build via CLI:
   ```bash
   xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator -configuration Debug -destination "generic/platform=iOS Simulator" build CODE_SIGNING_ALLOWED=NO
   ```

## Testing

### Unit Tests (`:composeApp` & `:weather`)
```bash
./gradlew :weather:testDebugUnitTest :composeApp:testDebugUnitTest
```

### Android Compose UI Tests (requires a running emulator/device)
```bash
./gradlew :composeApp:connectedDebugAndroidTest
```

### iOS Compilation & Test Compilation
```bash
./gradlew :weather:compileKotlinIosSimulatorArm64 :composeApp:compileKotlinIosSimulatorArm64 :composeApp:compileTestKotlinIosSimulatorArm64
```

## Reusing the `:weather` Module in Another KMP Project
1. Copy `weather/` into your project and add `include(":weather")` in `settings.gradle.kts`.
2. Add `implementation(project(":weather"))` to your host module's `commonMain.dependencies`.
3. Include `weatherModule` (`com.todokmp.weather.di.weatherModule`) in your Koin setup.
4. Render `WeatherRoute(onBack = { ... })` from your navigation graph.
