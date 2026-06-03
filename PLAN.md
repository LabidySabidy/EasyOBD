# Plan — EasyOBD v1

> Active work plan. One feature/phase at a time. Archive completed phases to `docs/plans/`.

## Goal
Ship a native Android app that records OBD-II diagnostic sessions and turns them into interactive, pro-grade visualizations with rule-based health insight — starting with a navigable module skeleton and dark instrument theme.

## Approach
Multi-module Android project modeled on Google's "Now in Android" architecture: `:core` modules for domain logic and data, `:feature` modules for UI surfaces. Build in dependency order — each phase produces something independently useful and testable. Develop ~90% off-car via `MockDataSource` and `ReplayDataSource` behind the `VehicleDataSource` abstraction.

## Phases

1. **Phase 0 — Foundations.** Module skeleton, Material 3 dark-default theme, NavigationSuiteScaffold with 4 tabs, Room database, VehicleDataSource interface + MockDataSource. *Goal: the shell navigates, dark theme reads "instrument cluster," placeholder numerics use the tabular data font.*

2. **Phase 1 — Record→review core loop.** Record extended FAB → connecting → recording (foreground service + notification + banner) → stop/save; incremental persistence; Session library with vehicle filter + search; Session Detail; Garage with multi-vehicle switching; Elm327DataSource + init handshake + polling engine (validated against Ircama emulator).

3. **Phase 2 — Drill-down + state hardening.** Session Detail → Chart Explorer with hero transition; synchronized-cursor multi-axis time-series + scatter + threshold-banded charts; DTC/freeze-frame viewer; CSV export; harden every empty/loading/error/recording state with specific ELM327 messaging + recovery.

4. **Phase 3 — Trends + per-car configuration.** Trends tab (tile→trend→detail, segmented selector, per-vehicle); per-car Rule Editor; semantic status system; outlier detection (z-score/IQR within operating-state bins); RPM×load heatmap; session compare/overlay.

5. **Phase 4 — Expressive polish (optional, isolated).** Selective Material 3 Expressive (spring motion, FAB shape-morph, recording pulse, contained loading indicators). *Guardrail: keep Expressive APIs isolated so a library change can't break core.*

## Files that will change (Phase 0)

| File | Change | Phase |
|---|---|---|
| `settings.gradle.kts` | Module includes, version catalog wiring | 0 |
| `build.gradle.kts` (root) | Plugin declarations, Hilt, Kotlin, Compose | 0 |
| `gradle/libs.versions.toml` | Version catalog with all dependencies | 0 |
| `:app/build.gradle.kts` | App module config, Compose, Hilt, Room | 0 |
| `:core:model/build.gradle.kts` | Pure Kotlin module | 0 |
| `:core:designsystem/build.gradle.kts` | Compose + M3 module | 0 |
| `:core:database/build.gradle.kts` | Room + Hilt module | 0 |
| `:core:obd/build.gradle.kts` | Coroutines module | 0 |
| `:core:data/build.gradle.kts` | Hilt + Room module | 0 |
| `:core:rules/build.gradle.kts` | Pure Kotlin module | 0 |
| `:core:testing/build.gradle.kts` | Coroutines module | 0 |
| `:feature:*/build.gradle.kts` | 8 feature modules | 0 |
| `:core:model/src/**` | Domain models (Vehicle, Session, Reading, Pid, Dtc, ThresholdRule, etc.) | 0 |
| `:core:designsystem/src/**` | M3 theme, typography, shapes, colors, reusable components | 0 |
| `:core:database/src/**` | Room entities, DAOs, type converters, database class | 0 |
| `:core:obd/src/**` | VehicleDataSource interface, ConnectionState, AdapterConfig | 0 |
| `:core:testing/src/**` | MockDataSource with synthetic curves | 0 |
| `:app/src/**` | Application class, nav graph, 4-tab shell, theme wiring | 0 |

## Acceptance criteria (Phase 0)

- [ ] Project compiles to APK in Android Studio with no errors
- [ ] NavigationSuiteScaffold renders 4 bottom tabs: Garage, Sessions, Trends, Settings
- [ ] Dark theme applied globally with instrument-cluster aesthetic (deep surfaces, cyan-amber accent)
- [ ] Tabular data font (JetBrains Mono) renders on placeholder numerics
- [ ] Room database compiles with all entities (Vehicle, Session, Reading, Dtc, FreezeFrame, ThresholdRule)
- [ ] VehicleDataSource interface is defined with all methods
- [ ] MockDataSource emits synthetic RPM + coolant + speed data
- [ ] All 16 Gradle modules resolve and compile

## Not in scope (v1)

- Live driving dashboard / HUD
- Manufacturer-specific (enhanced) PID decoding
- ECU flashing/tuning
- Cloud sync / accounts / social
- Standalone-ECU (ECUMaster) ingestion
- LLM-powered in-app analysis

## Open questions

- **App name** — "EasyOBD" is placeholder; final name from: PitWall, Telltale, Dyno, or other
- **Navigation library** — Navigation Compose 2.9.x assumed; switch to Navigation 3 if forward-looking bet preferred
- **Lexus IS engine** — treat as naturally-aspirated V6 on CAN (VQ35 ruleset) until confirmed

## Current step
Not started — awaiting TASKS.md for Phase 0 and scaffold approval.

## Notes
- Android app: Vercel deploy is N/A (web-only). GitHub repo creation proceeds after all 4 files are approved.
- No Playwright E2E (not a web app).
- This PLAN.md covers full v1; TASKS.md will detail only Phase 0 tasks.
