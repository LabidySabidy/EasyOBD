# Vision — EasyOBD

> Loaded at session start. The agent uses this to ground every decision in *what the app is supposed to be*.

## What this app is
A native Android app that connects to a standard OBD-II adapter, records full-resolution diagnostic sessions from the owner's cars, and turns that data into best-in-class interactive visualizations and rule-based health insight — reviewed after the drive.

## Who it's for
Kasim — a senior software engineer, data-visualization practitioner (Tableau/Power BI background), who owns and maintains several BMWs and friends' cars. Secondary: a few enthusiast friends who may use it on their own cars.

## What problem it solves
"I need to diagnose a car dropping into limp mode under sustained wide-open throttle. Consumer OBD apps (Torque, Car Scanner) are visually dated and analysis-shallow; pro tuning tools (HP Tuners, MoTeC i2) are analytically deep but dense and unapproachable. I want consumer-grade polish wrapping pro-grade analytical depth."

## How a user gets value
Connect OBD-II adapter → record a drive → open the session → explore interactive multi-axis time-series charts with synchronized cursors, threshold bands, scenario comparisons, and an RPM×load heatmap → get plain-language health insight from a rule-based engine → track component health trends over time per vehicle.

## What it's not
- **Not a live driving dashboard / HUD** — record-then-review, not a gauge cluster
- **Not a tuning/flashing tool** — read-only diagnostics
- **Not a commercial product** — personal tool and craft project
- **Not a cloud service** — local-first, single-device, no accounts
- **Not manufacturer-specific** — generic OBD-II (SAE J1979) only in v1
- **Not a drift-telemetry app** — not targeting motorsport lap analysis

## Success looks like
- A reproducible diagnosis of the E46 M54B30 limp-at-WOT within 3 recorded sessions
- App is installable via APK on the owner's phone and usable without instruction
- Session recording survives screen-off, backgrounding, and adapter disconnects without data loss
- A new car can be added by dropping in a profile JSON — no code changes

## Current phase
**Phase 0 — Foundations.** Module skeleton, Material 3 dark-default theme, NavigationSuiteScaffold with 4 tabs, Room database, VehicleDataSource interface + MockDataSource. *Goal: the shell navigates, dark theme reads "instrument cluster," and placeholder numerics use the tabular data font.*

## Architecture

**Components:**
- `:app` — Compose host, nav graph, DI wiring, theme application
- `:core:model` — pure Kotlin domain models (Reading, Session, Vehicle, Pid, Dtc, Rule…)
- `:core:designsystem` — Material 3 theme, color, typography, shapes, reusable components
- `:core:database` — Room entities, DAOs, type converters, migrations
- `:core:obd` — transport + ELM327 protocol + VehicleDataSource implementations
- `:core:data` — repositories (single source of truth), profile loading
- `:core:rules` — threshold rules engine + outlier/anomaly detection
- `:core:testing` — MockDataSource, ReplayDataSource, fixtures
- `:feature:onboarding` — welcome, add vehicle, pair adapter, permissions
- `:feature:garage` — vehicle list, add/switch, vehicle detail
- `:feature:sessions` — recording control + session library
- `:feature:sessiondetail` — session overview, DTC/freeze-frame, export
- `:feature:charts` — Chart Explorer: multi-axis time-series, scatter, heatmap
- `:feature:trends` — per-vehicle component health trends
- `:feature:settings` — connection, data, appearance, about

**Data flow:** Bluetooth/WiFi OBD adapter → `Elm327DataSource` (serializing actor, one-command-at-a-time) → `VehicleDataSource` interface → Repository → ViewModel (StateFlow) → Compose UI. All persistence through Room; profiles and rulesets as bundled JSON assets seeded at first launch.

**Key tech choices:** Kotlin, Jetpack Compose + Material 3 1.4.0, Room, Hilt DI, MPAndroidChart (baseline) + custom views (synchronized cursor, RPM×load heatmap), Navigation Compose 2.9.x, kotlinx.serialization, Coroutines + Flow, foreground service for recording.

## Constraints worth knowing
- **min SDK 26** (Android 8.0); target latest stable
- **Local-first** — fully functional with no network; no cloud dependency in v1
- **Developable off-car** — ~90% of development and testing must work without a real adapter or car, via MockDataSource, ReplayDataSource, and the Ircama ELM327 emulator
- **Bluetooth Classic SPP + BLE + WiFi** — ELM327 adapter communication; CompanionDeviceManager for pairing
- **K-line rate budget** — ISO 9141-2 (E46) is ~50-100ms/round-trip; channel set must be trimmable per session
- **Data integrity** — incremental persistence during recording; crash/power-off must never lose a session

## Domain glossary

| Term | Definition |
|---|---|
| **OBD-II** | On-Board Diagnostics II — standard interface for accessing vehicle ECU data (SAE J1979) |
| **PID** | Parameter ID — a standardized OBD-II data channel (e.g., 0x0C = RPM, 0x05 = coolant temp) |
| **ELM327** | A common microcontroller that translates OBD-II protocols to serial AT commands over Bluetooth/WiFi |
| **CAN** | Controller Area Network — modern OBD transport (ISO 15765-4); higher bandwidth than K-line |
| **K-line** | ISO 9141-2 — older OBD transport used by the E46; slower polling |
| **DTC** | Diagnostic Trouble Code — a stored fault code from the ECU |
| **Freeze Frame** | An ECU snapshot of PID values captured at the moment a DTC was set |
| **Operating State** | Classified window of engine operation: IDLE, CRUISE, WOT, COLD, WARM — used to gate threshold rules |
| **Fuel Trim (STFT/LTFT)** | Short-Term / Long-Term Fuel Trim — ECU corrections to the base fuel map (closed-loop only) |
| **Open Loop / Closed Loop** | ECU fueling modes: closed loop uses O2 feedback to trim fuel; open loop (WOT, cold start, limp) runs a fixed map |
| **Vehicle Profile** | A JSON config per car: supported PID set, fueling strategy (MAF vs. speed-density), default rules, display config |
| **LTTB** | Largest-Triangle-Three-Buckets — a display-decimation algorithm for rendering large time-series without aliasing |
| **Channel Set** | The subset of PIDs actively polled during a session; trimmable to maximize sample rate on slow transports |

**Avoided terms:** don't say "gauge" (the app is not a gauge display); don't say "tune" (read-only, no ECU writing); don't say "lap" or "run" (not a motorsport tool).
