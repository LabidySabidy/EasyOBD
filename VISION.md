# Vision — EasyOBD

> Updated for PRD v2.0. Loaded at session start. The agent uses this to ground every decision in *what the app is supposed to be*.

## What this app is
A native Android app that connects to a standard OBD-II adapter (or, in future, an ECUMaster ECU over CAN), records full-resolution diagnostic sessions from the owner's cars, and turns that data into best-in-class interactive post-session visualizations, rule-based health insight, predictive statistical forecasting, and a complete per-vehicle ownership record — versioned alignment/suspension specs, service history, build log, parts list, and shareable build sheet.

## Who it's for
Kasim — a senior software engineer, data-visualization practitioner (Tableau/Power BI background), enthusiast car builder and maintainer who owns and maintains several BMWs, a 350Z, and friends' cars. Secondary: a few enthusiast friends.

## What problem it solves
"I need to diagnose a car dropping into limp mode under sustained wide-open throttle. I want to correlate setup changes with data changes. I need to remember what parts are installed, when the oil was changed, and what the alignment specs were last season. Consumer OBD apps (Torque, Car Scanner) are visually dated and analysis-shallow; pro tuning tools (HP Tuners, MoTeC i2) are analytically deep but dense and unapproachable. No consumer app combines diagnostic depth with ownership tracking. I want one tool for both the phone and the wrench."

## How a user gets value
Connect OBD-II adapter → record a drive → open the session → explore interactive multi-axis time-series charts with synchronized cursors, threshold bands, scenario comparisons, GPS-linked map, and RPM×load heatmap → get plain-language health insight from a rule-based engine + predictive statistical forecasting → track component health trends over time → cross-reference telemetry against versioned alignment/suspension specs → maintain complete service history and build documentation — all local, all offline.

## Feature pillars (v2.0)

1. **The Moat — Post-session interactive analysis.** Synchronized multi-chart cursor, linked-region zoom, multi-axis time-series, scatter, threshold-banded charts, RPM×load heatmap, LTTB downsampling, GPS-linked map cursor, side-by-side session comparison.

2. **Issue Forecast — Predictive statistical health engine.** Linear regression trend detection + CUSUM drift detection over session history per PID per operating state. Projects time-to-threshold breach in sessions.

3. **Spec Store with Session Cross-Link.** Versioned alignment and suspension spec blocks (camber, toe, caster, spring rates, ride height, tire/offset) cross-linked to data sessions so setup changes are directly correlated with telemetry changes.

4. **Complete Ownership Record.** Service history, maintenance reminders, receipt/photo/PDF attachments, build log, parts list with costs, vehicle gallery, shareable build-sheet PDF + QR — the layer missing from every analytical OBD tool.

5. **Secondary: Live Monitoring.** Tiles / Gauges / Graph multi-representation live view, gauge editor, push-button tiles, per-channel alarms.

## What it's not
- **Not a live driving dashboard / HUD** — record-then-review is primary; live view is secondary
- **Not a tuning/flashing tool** — read-only diagnostics
- **Not a commercial product** — personal tool and craft project
- **Not a cloud service** — local-first, single-device, no accounts
- **Not manufacturer-specific** — generic OBD-II (SAE J1979) only in v1; ECUMaster CAN in future branch
- **Not a drift-telemetry app** — not targeting motorsport lap analysis

## Current phase
**Phase 1 — Record→Review Core.** Recording, session library, session detail with doorway cards, Chart Explorer with cursor and threshold bands, DTC with freeze frame, Garage, Channel Set, Settings, Rules, Trends, Onboarding. 63 tests green. Build clean.

## Architecture (v2.0)

**Existing (built):**
- `:app` — Compose host, nav graph, DI wiring, theme application
- `:core:model` — pure Kotlin domain models
- `:core:designsystem` — Material 3 dark theme, color, typography, shapes, reusable components
- `:core:database` — Room entities, DAOs, type converters, migrations
- `:core:obd` — transport + ELM327 protocol + VehicleDataSource implementations
- `:core:data` — repositories, RecordingManager
- `:core:rules` — threshold rules engine + operating-state classifier + outlier detection
- `:core:testing` — MockDataSource, ReplayDataSource, fixtures
- `:feature:onboarding` — 3-step welcome flow
- `:feature:garage` — vehicle list, add/switch, vehicle detail stub
- `:feature:sessions` — recording control + session library
- `:feature:sessiondetail` — session overview, DTC/freeze-frame, export
- `:feature:charts` — Chart Explorer with cursor, threshold bands
- `:feature:trends` — per-vehicle component health trends
- `:feature:settings` — connection, data, appearance, about
- `:feature:recording` — live recording screen
- `:feature:channels` — PID toggle config
- `:feature:dtc` — DTC + freeze frame details

**Planned (not built):**
- `:core:forecast` — Issue Forecast engine: session summary computation, linear regression, CUSUM drift detection, insight generation
- `:core:can` — ECUMaster CAN data source (Phase 5, separate branch)
- `:feature:vehicledetail` — rich per-vehicle surface (service, specs, build, gallery)
- `:feature:liveview` — multi-representation live monitoring (Tiles/Gauges/Graph)
- `:feature:maintenance` — service history, reminders, attachments
- `:feature:specs` — alignment + suspension versioned spec store
- `:feature:buildlog` — build entries, gallery, parts list, build sheet PDF+QR

## Key tech choices
Kotlin, Jetpack Compose + Material 3, Room, Hilt DI, Vico (charts), Navigation Compose, kotlinx.serialization, Coroutines + Flow, foreground service for recording. Future: OSMDroid (maps), ZXing (QR), Android PdfDocument (build sheet export).

## Constraints worth knowing
- **min SDK 26** (Android 8.0); target latest stable
- **Local-first** — fully functional with no network; no cloud dependency
- **Developable off-car** — ~90% of development works without a real adapter or car
- **K-line rate budget** — ISO 9141-2 (E46) is ~50-100ms/round-trip
- **Data integrity** — incremental persistence during recording; crash/power-off must never lose a session
- **GPS logging optional** — toggleable; battery impact considered
