# EasyOBD

> A native Android OBD-II diagnostic app with best-in-class interactive post-session visualizations, predictive health forecasting, and complete per-vehicle ownership records — all local, all offline.

---

## What it is

EasyOBD connects to a standard ELM327 OBD-II adapter, records full-resolution diagnostic sessions from your cars, and turns that data into interactive multi-axis time-series charts with synchronized cursors, threshold bands, scenario comparisons, and a rule-based health engine with statistical trend forecasting.

Plus a **complete ownership record**: versioned alignment/suspension specs, service history, build log, parts list, and shareable build sheet — the layer missing from every other OBD tool.

---

## Why

Consumer OBD apps (Torque, Car Scanner) are visually dated and analytically shallow. Pro tuning tools (HP Tuners, MoTeC i2) are deep but dense and unapproachable. No consumer app combines **diagnostic depth with ownership tracking**. EasyOBD does both — designed by an enthusiast for enthusiasts.

---

## Feature pillars

### 1. Post-Session Interactive Analysis
- Synchronized multi-chart cursor with linked-region zoom
- Multi-axis time-series, scatter, and threshold-banded charts
- RPM×load heatmap
- LTTB downsampling for smooth rendering of million-point sessions
- Side-by-side session comparison
- GPS-linked map cursor

### 2. Issue Forecast — Predictive Health Engine
- Linear regression trend detection over session history
- CUSUM drift detection per PID per operating state
- Projects time-to-threshold breach in sessions

### 3. Complete Ownership Record
- Versioned alignment and suspension spec blocks (camber, toe, caster, spring rates, ride height, tire/offset)
- Service history with maintenance reminders
- Receipt, photo, and PDF attachments
- Build log and parts list with costs
- Shareable build-sheet PDF + QR code

### 4. Spec Store with Session Cross-Link
- Alignment/suspension specs versioned over time
- Cross-linked to data sessions so setup changes are directly correlated with telemetry changes

### 5. Live Monitoring (secondary)
- Tiles, Gauges, and Graph multi-representation live view
- Gauge editor with push-button tiles
- Per-channel alarms

---

## Tech stack

| Layer | Tech |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 (dark theme) |
| Architecture | Multi-module with Hilt DI |
| Database | Room (SQLite) with migrations |
| Charts | Vico |
| Navigation | Navigation Compose |
| Serialization | kotlinx.serialization |
| Concurrency | Coroutines + Flow |
| OBD transport | Bluetooth SPP + ELM327 protocol |
| Recording | Foreground service with incremental persistence |
| Testing | JUnit + Compose testing |
| Min SDK | 26 (Android 8.0) |

---

## Architecture

```
EasyOBD/
├── :app                          # Compose host, nav graph, DI wiring, theme
├── :core:model                   # Pure Kotlin domain models
├── :core:designsystem            # Material 3 dark theme, color, typography, components
├── :core:database                # Room entities, DAOs, type converters, migrations
├── :core:obd                     # Transport + ELM327 protocol + VehicleDataSource
├── :core:data                    # Repositories, RecordingManager
├── :core:rules                   # Threshold rules engine + operating-state classifier
├── :core:testing                 # MockDataSource, ReplayDataSource, fixtures
├── :feature:onboarding           # 3-step welcome flow
├── :feature:garage               # Vehicle list, add/switch
├── :feature:sessions             # Recording control + session library
├── :feature:sessiondetail        # Session overview, DTC/freeze-frame, export
├── :feature:charts               # Chart Explorer with cursor and threshold bands
├── :feature:trends               # Per-vehicle component health trends
├── :feature:settings             # Connection, data, appearance, about
├── :feature:recording            # Live recording screen
├── :feature:channels             # PID toggle config
└── :feature:dtc                  # DTC + freeze frame details
```

---

## Setup

```bash
# 1. Clone
git clone https://github.com/LabidySabidy/EasyOBD.git
cd EasyOBD

# 2. Open in Android Studio
# 3. Sync Gradle
# 4. Run on device or emulator

# Tests
./gradlew test
```

---

## Develop off-car

~90% of development works without a real adapter or car. The `:core:testing` module provides:

- **MockDataSource** — generates synthetic PID data
- **ReplayDataSource** — replays recorded sessions from fixtures
- **ELM327-emulator** — a Python script that emulates an ELM327 adapter over TCP for end-to-end testing

```bash
# Run the emulator
python ELM327-emulator/elm_emulator.py

# Or use Gradle task
./gradlew :app:installDebug
```

---

## Design constraints

- **Local-first** — fully functional with no network; no cloud dependency
- **Offline** — no accounts, no sync, single-device
- **Data integrity** — incremental persistence during recording; crash/power-off must never lose a session
- **Read-only diagnostics** — no tuning, no flashing
- **Generic OBD-II** — SAE J1979 only (ECUMaster CAN in future branch)
- **No motorsport lap analysis** — record-then-review, not live HUD

---

## Screenshots

| Garage | Sessions | Charts | Settings |
|---|---|---|---|
| ![Garage](screenshots/garage.png) | ![Sessions](screenshots/sessions.png) | ![Charts](screenshots/charts.png) | ![Settings](screenshots/settings.png) |

---

## Roadmap

### Current — Phase 1
- Recording, session library, session detail
- Chart Explorer with cursor and threshold bands
- DTC with freeze frame
- Garage, Channel Set, Settings, Rules, Trends, Onboarding

### Planned
- Issue Forecast engine (linear regression + CUSUM)
- Rich vehicle detail (service, specs, build, gallery)
- Live monitoring with configurable gauges
- ECUMaster CAN data source (separate branch)

---

## Author

**Kasim Alam** — senior software engineer, data-visualization practitioner, enthusiast car builder.

---

## License

MIT
