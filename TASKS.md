# Tasks — EasyOBD

> Granular task list. Task IDs increment monotonically across the project's lifetime.

## Active

- [ ] T-001 — Set up Gradle version catalog and root build scripts
  - **Done when:** `gradle/libs.versions.toml` declares all Phase 0 dependencies (Kotlin, Compose, M3, Room, Hilt, Navigation Compose, Coroutines, MPAndroidChart); root `build.gradle.kts` applies Android, Kotlin, Hilt, KSP plugins; root `settings.gradle.kts` includes all 16 modules with `include(":core:model")` etc.

- [ ] T-002 — Create all 16 module directories with build.gradle.kts files
  - **Done when:** Each module (`:app`, 7 `:core:*`, 8 `:feature:*`) has a `build.gradle.kts` with correct plugin applications (Android Library or Application, Kotlin, Hilt, KSP) and dependency declarations from the version catalog; `settings.gradle.kts` resolves all module paths.

- [ ] T-003 — Define domain models in `:core:model`
  - **Done when:** Data classes exist for `Vehicle`, `Session`, `Reading`, `Dtc`, `FreezeFrame`, `ThresholdRule`, `VehicleProfile`, `Pid` (enum/sealed class), `AdapterConfig`, `ConnectionState` (enum), `ConnectionInfo`, `OperatingState` (enum: IDLE/CRUISE/WOT/COLD/WARM); all models match the PRD Section 6 schema; module compiles with no Android dependencies (pure Kotlin).

- [ ] T-004 — Implement Material 3 dark-default theme in `:core:designsystem`
  - **Done when:** `Theme.kt` applies a dark color scheme with instrument-cluster aesthetic (deep surfaces, cyan/amber primary accent, steel/graphite secondary); typography defines two families (display/heading face + JetBrains Mono tabular data face with custom `metricLarge`/`metricMedium` styles); shapes (medium 12dp cards, large 16dp sheets, pill chips); `CompositionLocal` for semantic status colors (healthy green / caution amber / alarm red, distinct from M3 error); module compiles.

- [ ] T-005 — Set up Room database in `:core:database`
  - **Done when:** Room entities match the PRD data model (`VehicleEntity`, `SessionEntity`, `ReadingEntity`, `DtcEntity`, `FreezeFrameEntity`, `ThresholdRuleEntity`); DAOs defined with query methods for Phase 0 (insert, list, get by ID); type converters for enums and timestamps; `AppDatabase` class with all entities and version = 1; KSP wired for Room annotation processing; module compiles.

- [ ] T-006 — Define `VehicleDataSource` interface in `:core:obd`
  - **Done when:** Interface has all methods from PRD Section 5.2 (`connectionState: StateFlow<ConnectionState>`, `connect(config)`, `supportedPids()`, `readings(channels, intervalHint)`, `readDtcs()`, `readFreezeFrame()`, `disconnect()`); `ConnectionState` sealed class (Disconnected/Connecting/Connected/Error(msg)); `AdapterConfig` data class (address, transport enum: SPP/BLE/WiFi); module compiles (pure Kotlin + Coroutines).

- [ ] T-007 — Implement `MockDataSource` in `:core:testing`
  - **Done when:** `MockDataSource` implements `VehicleDataSource`; `connect()` returns a synthetic `ConnectionInfo` with fake VIN and supported PIDs; `readings()` emits a Flow of synthetic data (RPM, coolant temp, vehicle speed, throttle position) using realistic curves (e.g., sine-wave RPM idle→cruise oscillation); injectable fault scenarios (e.g., `injectFault(pid, abnormalValue)`); module compiles.

- [ ] T-008 — Stub repository layer in `:core:data`
  - **Done when:** Repository interfaces defined for `SessionRepository`, `VehicleRepository`, `ThresholdRuleRepository`, `DtcRepository`; Room-backed implementations stubbed (insert + list queries for Phase 0 entities); Hilt module (`@Module`) provides repository bindings; module compiles.

- [ ] T-009 — Stub rules engine in `:core:rules`
  - **Done when:** `RuleEvaluator` class skeleton exists with method `evaluate(readings: List<Reading>, rules: List<ThresholdRule>): List<RuleEvaluation>`; `OperatingStateClassifier` skeleton with `classify(rpm, load, coolantTemp): OperatingState`; module compiles (pure Kotlin, depends on `:core:model`).

- [ ] T-010 — Implement top-level navigation shell in `:app`
  - **Done when:** `MainActivity` hosts `NavigationSuiteScaffold` with 4 bottom tabs (Garage, Sessions, Trends, Settings); each tab destination renders a placeholder composable with its title and a metric readout in the tabular data font (JetBrains Mono); dark theme applied via `EasyOBDTheme` wrapper; `@HiltAndroidApp` Application class; Hilt wired; module compiles.

- [ ] T-011 — Verify full project builds and runs on emulator
  - **Done when:** `./gradlew assembleDebug` exits 0; APK installs on Android emulator (API 26+); NavigationSuiteScaffold renders 4 tabs; tab switching works; dark theme is applied; at least one placeholder metric renders in JetBrains Mono.

## In progress

<!-- (empty) -->

## Done

<!-- (empty) -->

## Blocked

<!-- (empty) -->
