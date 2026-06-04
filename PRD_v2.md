# Product Requirements Document — Android OBD-II Diagnostic & Health App
## v2.0 — Refined PRD (incorporating competitive research selections)

**Working title:** *(TBD — e.g. "PitWall", "Telltale", "Dyno")*
**Version:** 2.0 (refined from v1.0 after competitive research)
**Owner:** Kasim
**Audience:** AI coding agent + the owner
**Status:** Ready for scaffolding

---

## 0. What changed from v1.0

| Area | Change |
|---|---|
| **Live monitoring** | Upgraded from "minimal / deprioritized" to a proper secondary feature surface: multi-representation Tiles/Gauges/Graph (A1), gauge editor (A2), push-button tiles (A3), adjustable channel alarms (A5) |
| **Post-session analysis** | Added in-log bookmarks/markers (B1), linked map + raw-value cursor readout in Session Detail (B2), side-by-side session comparison (B3) |
| **GPS logging** | Added to recording foreground service (required for B2 map; toggleable for battery) |
| **Diagnostics** | Added Mode $06 / I-M readiness monitors (C2), plain-language severity framing (C3), Issue Forecast predictive engine (C4) |
| **Maintenance layer** | Full service/repair/oil-change history timeline (D1), reminders by date/odometer (D2), receipt/photo/PDF attachment (D3) |
| **Spec store** | Custom fields with icons (E1), dated-revision alignment spec block (E2), dated-revision suspension spec block (E3), spec↔session cross-link (E5) |
| **Build documentation** | Build log with TMM-style IA (F1), system-grouped build sheet (F2), parts list with prices (F3), vehicle gallery + spec header (F4), shareable PDF export + QR (F5), wishlist/planned mods (F6) |
| **Garage & connectivity** | Per-vehicle connection profiles as first-class objects (G2), auto-record dependent PIDs (G3), guided per-vehicle setup wizard (G4) |
| **ECUMaster CAN branch** | Future: raw-CAN data source (H1), EMU channel decode (H2), serial-stream path (H3), .canx/DBC import (H4) |
| **Data model** | 12 new Room tables |
| **Modules** | 5 new feature modules, 2 new core modules |
| **Dependencies** | OSMDroid (maps), PDF generation (Android PdfDocument), ZXing (QR), kotlinx-statistics or custom regression/CUSUM |
| **Build phases** | Expanded from 4 to 5 phases; H1-H4 deferred to a separate ECU branch track |

---

## 1. Product overview

An Android-native, Material 3 app that connects to a standard OBD-II adapter (or, in future, a standalone ECUMaster ECU over CAN), records full-resolution logging sessions from the owner's cars, and turns that data into best-in-class interactive post-session visualizations, rule-based health insight, predictive statistical forecasting, and a complete per-vehicle ownership record including versioned alignment/suspension specs, service history, and a shareable build sheet.

### 1.1 Identity in one sentence
**"Record, understand, and document your cars — diagnostic depth for the enthusiast who uses both their phone and a wrench."**

### 1.2 Feature pillars (v2.0)

1. **The Moat — Post-session interactive analysis.** Synchronized multi-chart cursor, linked-region zoom, multi-axis time-series, scatter with color-as-third-dimension, threshold-banded charts, RPM×load heatmap, LTTB downsampling. No competitor offers this.

2. **Issue Forecast — Predictive statistical health engine.** Trend detection (linear regression) and drift detection (CUSUM) over session history per PID per operating state. Projects time-to-threshold breach in sessions. The owner's statistical background makes this a genuinely differentiated feature.

3. **Spec Store with Session Cross-Link.** Versioned alignment and suspension spec blocks (camber, toe, caster, spring rates, ride height, tire/offset) cross-linked to data sessions so the owner can correlate setup changes with telemetry changes. No competitor has this.

4. **Complete Ownership Record.** Service history, maintenance reminders, receipt storage, build log, parts list with costs, vehicle gallery — the layer missing from every analytical OBD tool.

5. **Secondary: Live Monitoring.** Multi-representation live view (Tiles / Gauges / Line-graph), gauge editor, push-button tiles, and per-channel alarms — a proper live feature, but not the headline.

### 1.3 Non-goals (v2.0, unchanged)

- Lap timers, drag timers, GPS start/finish lines.
- OEM/enhanced BMW module deep access (e.g., EWS, airbag, body — generic OBD-II only in v1-v3).
- LLM-powered in-app analysis (v3+; v1-v2 use static rules + statistical engine).
- Cloud sync / social / community.
- Parts store / commerce / repair booking.

---

## 2. Users & context

*(Unchanged from v1.0 — see vehicle table. [ASSUMPTION] on Lexus IS engine still open.)*

Vehicles in scope (v1):

| Vehicle | Engine | OBD transport | Key notes |
|---|---|---|---|
| BMW E46 330ci | M54B30 (NA I6) | ISO 9141-2 K-line | Primary limp diagnostic target; slower polling |
| BMW E92 335i | N54 (twin-turbo I6) | CAN ISO 15765-4 | Turbo → boost/MAP + HPFP rules |
| Nissan 350Z | VQ35 (NA V6) | Year-dependent | '08-'09 CAN; earlier K-line |
| Lexus IS | V6 **[ASSUMPTION: NA, confirm engine]** | CAN | Turbo/NA TBD — affects rules |

---

## 3. Platform & technology stack

| Concern | Choice | Notes |
|---|---|---|
| Platform | Android phone-first | min SDK 26 [ASSUMPTION] |
| Language | Kotlin | |
| UI | Jetpack Compose + Material 3 | dark-default instrument theme |
| `material3` | **1.4.0 stable** baseline | Expressive = opt-in, experimental |
| Architecture | MVVM, unidirectional data flow | ViewModel → StateFlow → Compose |
| Async | Coroutines + Flow | |
| DI | Hilt | |
| Persistence | Room (SQLite) | |
| Preferences | DataStore | |
| Navigation | Navigation Compose 2.9.x | [ASSUMPTION; Nav3 as alternative] |
| Charts | MPAndroidChart + custom views | synced cursor, heatmap = custom |
| Maps | **OSMDroid** (Apache 2.0) | offline tiles, no API key |
| Profiles/rules | kotlinx.serialization (JSON) | per-vehicle profiles as data |
| Bluetooth | Classic SPP + BLE + WiFi | |
| Shared-element transitions | Compose animation 1.10+ (stable) | |
| Statistical engine (C4) | Custom Kotlin (linear regression, CUSUM) | simple enough to own; no lib needed |
| PDF export (F5) | Android `PdfDocument` API | built-in; no dependency |
| QR generation (F5) | **ZXing Android Embedded** | Apache 2.0 |
| GPS | `FusedLocationProviderClient` in foreground service | optional/toggleable |
| Full-text search | Room FTS5 extension | for service records, build entries |

---

## 4. Design principles

*(Unchanged from v1.0 with one addition.)*

1. Record then review. The whole app is scaffolding around the moment you open a log.
2. Glance-simple, drill-down-deep. Progressive disclosure everywhere.
3. Data is the hero; chrome is quiet. Dark instrument aesthetic, tabular numerics.
4. One generic data path + per-vehicle profiles. Adding a car is config, not code.
5. State handling is a feature. Empty/loading/error/recording are first-class.
6. Build for off-car development. If you can't build it on the couch, the design is wrong.
7. **The spec store is the memory the owner's notebook replaces.** Alignment and suspension specs belong in the app, versioned, and linked to data sessions.

---

## 5. Architecture

### 5.1 Module structure (updated)

```
:app                       // Compose host, nav graph, DI wiring, theme
:core:model                // domain models (Reading, Session, Vehicle, Pid, Dtc,
                           //   ServiceRecord, AlignmentSpec, SuspensionSpec,
                           //   BuildEntry, GaugeDashboard, ForecastInsight...)
:core:designsystem         // M3 theme, color, typography, shapes, components
:core:database             // Room entities, DAOs, migrations, converters, FTS
:core:obd                  // transport + ELM327 protocol + VehicleDataSource impls
:core:data                 // repositories (single source of truth)
:core:rules                // threshold engine, operating-state classifier
:core:forecast             // NEW — Issue Forecast: SessionSummary computation,
                           //   regression/CUSUM trend detection, insight generation
:core:testing              // MockDataSource, ReplayDataSource, fixtures
:feature:onboarding
:feature:garage            // vehicle cards, active-vehicle switching
:feature:vehicledetail     // NEW (split from garage) — rich per-vehicle surface
:feature:sessions          // recording FAB + session library
:feature:liveview          // NEW — multi-representation live monitoring
:feature:sessiondetail     // session summary + chart entry + DTC entry
:feature:charts            // the Chart Explorer (the moneymaker)
:feature:trends            // health trends + Issue Forecast Insights
:feature:maintenance       // NEW — service history, reminders, attachments
:feature:specs             // NEW — alignment + suspension versioned spec store
:feature:buildlog          // NEW — build entries, gallery, parts list, build sheet
:feature:settings
:core:can                  // FUTURE — ECUMaster CAN data source (H1-H4)
```

### 5.2 The data-source abstraction (unchanged from v1.0)

```kotlin
interface VehicleDataSource {
    val connectionState: StateFlow<ConnectionState>
    suspend fun connect(config: AdapterConfig): Result<ConnectionInfo>
    suspend fun supportedPids(): Set<Pid>
    fun readings(channels: Set<Pid>, intervalHint: Duration): Flow<Reading>
    suspend fun readDtcs(): List<Dtc>
    suspend fun readFreezeFrame(): List<FreezeFrameDatum>
    fun disconnect()
}
```

Implementations: `Elm327DataSource` (v1), `MockDataSource` (testing), `ReplayDataSource` (testing), `EcuMasterCanDataSource` (FUTURE — H1-H4).

### 5.3 ELM327 protocol layer

*(Unchanged from v1.0 — see Section 5.3 of PRD v1.0. Serial-command discipline, AT init, configurable channel set, K-line rate budget all apply.)*

### 5.4 New: GPS logging layer

Added to the foreground recording service. When enabled (user toggle in Settings → Recording):
- Request `ACCESS_FINE_LOCATION` runtime permission (explain in-context before system dialog).
- Subscribe to `FusedLocationProviderClient` in the foreground service; emit `GpsPoint` rows batched to Room.
- GPS logging is **optional** (battery impact) — default ON but toggleable per-session at record-start. Foreground service type expands to include `location` when enabled.

---

## 6. Data model (Room) — complete updated schema

```
// ─────────────────────────────────────────
// EXISTING TABLES (unchanged from v1.0)
// ─────────────────────────────────────────

Vehicle(
  id, name, make, model, year, engineCode,
  profileId,          // FK → bundled VehicleProfile JSON asset
  photoUri?,
  horsepower?,        // claimed/dyno-verified WHP (F4)
  drivingStyle?,      // e.g. "Drift", "Street", "Track" (F4)
  createdAt
)

Session(
  id, vehicleId FK, startedAt, endedAt, label, notes?,
  distanceMeters?, sampleCount, channelSetJson,
  alignmentSpecId?,   // NEW — FK → AlignmentSpec at time of recording (E5)
  suspensionSpecId?   // NEW — FK → SuspensionSpec at time of recording (E5)
)

Reading(
  id, sessionId FK, tsMillis, pid, value: Double, rawHex?
)  // INDEX (sessionId, tsMillis), INDEX (sessionId, pid)

Dtc(id, sessionId FK, code, description, status)

FreezeFrame(id, sessionId FK, dtcCode?, pid, value)

ThresholdRule(
  id, vehicleId FK, pid, operatingState,
  greenLow, greenHigh, yellowLow, yellowHigh, redLow, redHigh,
  explanationHigh, explanationLow, enabled
)

// ─────────────────────────────────────────
// NEW TABLES
// ─────────────────────────────────────────

// GPS track (B2 — map in Session Detail)
GpsPoint(
  id, sessionId FK, tsMillis,
  latitude: Double, longitude: Double,
  altitudeM?: Double, accuracyM?: Float, speedMs?: Float
)  // INDEX (sessionId, tsMillis)

// Gauge dashboard config (A1, A2)
GaugeDashboard(
  id, vehicleId FK, name, isDefault: Boolean,
  layoutJson        // serialized list of GaugeTile configs
)

GaugeTile(
  id, dashboardId FK, pid, label?,
  displayType,      // RADIAL | DIGITAL | BAR_VERTICAL | BAR_HORIZONTAL | TEXT_STATE
  x, y, width, height,      // grid position + span (e.g. 12-column grid)
  minVal: Double, maxVal: Double,
  styleJson?,       // colors, thresholds for radial zones
  alarmEnabled: Boolean,
  alarmLow?: Double, alarmHigh?: Double,
  isPushButton: Boolean,    // A3 — reset trip PIDs or toggle log
  pushAction?       // RESET_TRIP | TOGGLE_LOG
)

// Session summary for Issue Forecast (C4)
SessionSummary(
  id, sessionId FK, vehicleId FK,
  pid, operatingState,
  mean: Double, p25: Double, p75: Double, p90: Double,
  sampleCount: Int, sessionStartedAt: Long
)  // INDEX (vehicleId, pid, operatingState, sessionStartedAt)

// Issue Forecast insights (C4)
ForecastInsight(
  id, vehicleId FK, pid, operatingState,
  forecastType,     // TRENDING_WARN | TRENDING_ALARM | STEP_CHANGE | STABLE_RECOVERY
  confidence: Float,        // 0–1 (R² for regression, CUSUM score for drift)
  slope: Double?,           // change-per-session
  baselineMean: Double?,
  projectedBreachSession: Int?,  // sessions until threshold breach, null if no breach projected
  message,          // human-readable: "STFT B1 has been creeping lean at +0.8%/session
                    //   over the last 8 sessions. At this rate it may breach the caution
                    //   threshold (~+10%) in approximately 5 sessions."
  generatedAt: Long,
  dismissedAt?: Long
)

// Maintenance / service history (D1, D2, D3)
ServiceRecord(
  id, vehicleId FK,
  date, odometer?,
  type,             // OIL_CHANGE | TIRE_ROTATION | BRAKE_SERVICE | ALIGNMENT |
                    //   FLUID_FLUSH | FILTER | INSPECTION | REPAIR | OTHER
  shop?,
  costCents?: Long, // store in cents for precision
  notes?,
  createdAt
)

ServiceReminder(
  id, vehicleId FK,
  type,
  lastServiceDate?, lastServiceOdometer?,
  intervalDays?, intervalOdometer?,    // either or both
  nextDueDateMs?, nextDueOdometer?,
  dismissed: Boolean
)

// Generic attachment (D3 — polymorphic: applies to ServiceRecord, BuildEntry, etc.)
Attachment(
  id,
  ownerType,        // SERVICE_RECORD | BUILD_ENTRY | VEHICLE
  ownerId: String,
  uri,              // content URI (Room will not hold the bytes)
  mimeType,
  displayName?,
  createdAt
)

// Alignment spec revisions (E2)
AlignmentSpec(
  id, vehicleId FK,
  effectiveDate,
  frontCamberDeg?: Double,  rearCamberDeg?: Double,
  frontToeDeg?: Double,     rearToeDeg?: Double,    // + = toe-in
  frontCasterDeg?: Double,
  notes?,
  createdAt
)  // every row is a revision; latest = highest effectiveDate

// Suspension / wheel spec revisions (E3)
SuspensionSpec(
  id, vehicleId FK,
  effectiveDate,
  frontSpringRateKgMm?: Double, rearSpringRateKgMm?: Double,
  frontRideHeightMm?: Double,   rearRideHeightMm?: Double,
  // Front wheel/tire
  frontTireWidth?: Int, frontTireProfile?: Int, frontTireRimIn?: Int,
  frontOffsetMm?: Int,  frontSpacerMm?: Int,
  // Rear wheel/tire
  rearTireWidth?: Int,  rearTireProfile?: Int,  rearTireRimIn?: Int,
  rearOffsetMm?: Int,   rearSpacerMm?: Int,
  notes?,
  createdAt
)

// Custom vehicle fields (E1)
CustomVehicleField(
  id, vehicleId FK,
  label,
  iconKey,          // maps to a Material Symbol name
  value,
  sortOrder: Int
)

// Build log entries (F1, F2, F3)
BuildEntry(
  id, vehicleId FK,
  group,            // STEERING | WHEELS | SUSPENSION | DRIVETRAIN | ENGINE |
                    //   EXHAUST | BRAKE | ELECTRONIC | EXTERIOR | INTERIOR | OTHER
  status,           // INSTALLED | PLANNED | REMOVED
  name,
  partNumber?,
  vendorUrl?,
  costCents?: Long,
  installedDate?,
  notes?,
  createdAt
)
// Note: FTS5 virtual table for BuildEntry.name + notes for search

// Vehicle gallery (F4)
GalleryItem(
  id, vehicleId FK,
  uri,
  caption?,
  capturedAt?: Long,
  createdAt
)

// Mode $06 / I-M monitor results (C2)
OBDMonitor(
  id, sessionId FK,
  testId: Int, componentId: Int,
  description?,
  minValue: Double, maxValue: Double, actualValue: Double,
  status           // PASS | FAIL | NO_TEST
)
```

**Key schema notes:**
- `Session.alignmentSpecId` and `Session.suspensionSpecId` are nullable FKs to the spec tables set at recording start — this is the E5 cross-link. If the user has no spec entered, these remain null.
- `ServiceRecord.type` and `BuildEntry.group` are sealed string constants (not enums, for forward-compatibility with future custom types).
- Receipt/photo bytes are NOT stored in Room — only the content URI. The app manages file storage in app-private storage (`filesDir`).
- `SessionSummary` is computed and written to Room on session close, not on-the-fly. The Issue Forecast engine reads this table.
- `AlignmentSpec` and `SuspensionSpec` are append-only revision logs. The "current" spec is always the row with the highest `effectiveDate`. Never UPDATE — only INSERT new revisions.

---

## 7. Functional requirements — OBD connection & recording

*(Largely unchanged from v1.0. Key updates below.)*

### 7.1 Per-vehicle connection profiles (G2 — new)

A `ConnectionProfile` (stored in `VehicleProfile` JSON or a dedicated Room entity) captures:
- Adapter pairing info (address/hostname, type: BT_CLASSIC | BLE | WIFI)
- Forced protocol override (AUTO | ISO_9141_2 | ISO_15765_4_CAN | ...)
- Default PID channel set for this vehicle
- Whether to auto-connect when this vehicle is active

Per-vehicle connection profile is selected as part of Garage → Vehicle Detail → Settings sub-section. When a user starts recording, the app uses the active vehicle's connection profile to configure the adapter — no manual reconfiguration between cars.

### 7.2 Auto-record dependent PIDs (G3 — new)

When a PID is added to a session's channel set, the app consults the `VehicleProfile`'s PID-dependency map and automatically includes any required supporting PIDs. For example: requesting STFT B1 should also capture LTFT B1 (they're semantically paired); requesting vehicle speed should also log elapsed mileage for the session. This is transparent to the user — they see the primary channel; dependents are logged silently and queryable.

### 7.3 Guided per-vehicle setup wizard (G4 — new)

On "Add Vehicle" (or on first tap of a vehicle that has no connection profile):
- **Step 1 — Identity:** searchable make/model/year table (seeded for E46, E92 335i, 350Z, Lexus IS; plus "Custom"). Selecting from the table pre-fills engine code, expected protocol, and a default PID profile. Editing a pre-seeded field shows a min/max hint tooltip (Haltech Connect pattern — e.g. "Compression ratio: 8.0–13.0 : 1 for naturally aspirated M54").
- **Step 2 — Adapter:** pair via CompanionDeviceManager; auto-detect protocol (with override option); test connection with a `010C` RPM read — show success/failure with specific advice per failure type.
- **Step 3 — Channel set:** pre-selected by the vehicle profile; user can add/remove PIDs. Estimated sample rate displayed based on protocol speed and channel count ("~3.2 scans/sec on K-line with 5 channels").
- **Step 4 — Initial specs (optional):** prompt for current alignment + suspension specs now, or skip ("You can add these later from Vehicle Detail").

---

## 8. Functional requirements — live monitoring (new feature surface)

Live monitoring is a **secondary feature** — not the headline, but now a real, capable surface accessed during or outside a recording session.

### 8.1 Entry points

- From Sessions screen during recording: a "Live View" button in the recording banner, or a dedicated Live View tab in the recording state, leads to the live monitoring screen.
- Outside of recording: tappable from Garage → Vehicle Detail → "Live" quick-action (requires adapter connected).

### 8.2 Multi-representation live view (A1)

The live view offers three representations of the same active channel set, switchable via a Material 3 segmented control at the top:

- **Tiles** — large numeric + label + unit cards with a colored status indicator (healthy/caution/alarm per ThresholdRule). Scrollable grid. Good for at-a-glance.
- **Gauges** — analog radial gauges + digital readouts, arranged per the current `GaugeDashboard` layout. Scrollable.
- **Graph** — rolling time-series line chart (last N seconds, configurable: 30s / 60s / 2min). Multi-axis; channels color-coded. No sync cursor in live mode (use post-session for that).

All three representations use the same live `Flow<Reading>` from the polling engine. Switching between them has no effect on what is being recorded — the full channel set is always logged to Room regardless of the live view mode.

### 8.3 Gauge editor (A2)

Press-and-hold any gauge in the Gauges representation opens a bottom sheet editor:
- Change the PID (searchable from the vehicle's supported PID list).
- Change display type (RADIAL / DIGITAL / BAR_VERTICAL / BAR_HORIZONTAL / TEXT_STATE).
- Set size (1×1 / 2×1 / 2×2 grid units).
- Set min/max range.
- Choose a style template (instrument-dark / instrument-light / minimal).
- Alarm: enable/disable, set low/high thresholds and alert type (visual flash / haptic / sound).

Changes auto-save to `GaugeDashboard`. Multiple saved dashboard layouts per vehicle (e.g. "Drift session," "Diagnostics," "Daily").

### 8.4 Push-button tiles (A3)

Any tile or gauge slot can be configured as a push-button instead of a readout. Supported actions:
- **Reset trip PIDs** (reset trip distance, avg/instant fuel economy accumulators).
- **Toggle session recording** (start if stopped, stop if running) — the same action as the FAB, accessible here for convenience.

### 8.5 Out-of-range alarms (A5)

Each `GaugeTile` can have an alarm defined (see schema). When a reading breaches `alarmLow` or `alarmHigh`, the tile or gauge pulses red and (if enabled) a haptic burst fires. Alarms are suppressed during operating states where they're not valid (governed by the linked `ThresholdRule`'s `operatingState` gate, if a rule exists for this PID) to avoid nuisance alarms at cold start or WOT open-loop.

---

## 9. Functional requirements — post-session analysis

### 9.1 GPS logging & map in Session Detail (B2)

Sessions optionally record a `GpsPoint` track. When GPS data exists for a session:

**Session Detail → Explore Charts → the chart view gains a linked map panel at the top (or as a toggle):**
- **OSMDroid map** showing the GPS track as a colored polyline, color-encoded by any selected channel (default: vehicle speed).
- **Linked cursor:** when the user drags the cursor on the time-series chart below, a corresponding position marker moves on the map to show where the car was at that timestamp. Tapping a point on the map scrolls the time-series cursor to that timestamp.
- **Speed-vs-time graph** (or any channel vs. time) synchronized with the map.
- **Raw-value readout bar** showing all active channels' values at the current cursor timestamp (TrackAddict Lap Detail pattern).

**Acceptance:**
- [ ] Dragging the chart cursor moves the map marker; tapping the map moves the chart cursor.
- [ ] Raw-value bar updates in real time as cursor moves.
- [ ] If no GPS data for session, map panel is hidden gracefully with a "GPS not recorded" note.

### 9.2 In-log bookmarks/markers (B1)

During recording, a tap on a "Bookmark" push-button tile (or the recording banner's bookmark icon) inserts a `Reading` row with a special pseudo-PID (`BOOKMARK`) + optional label (quick-label bottom sheet: "WOT run," "Limp event," "Interesting"). Bookmarks appear as vertical marker lines on all time-series charts in the Chart Explorer. Tapping a marker shows the label and all channel values at that timestamp.

**Acceptance:**
- [ ] Bookmarks inserted during recording appear as labeled vertical lines in post-session charts.
- [ ] Bookmarks are searchable and listed in a "Session events" section of Session Detail.

### 9.3 Side-by-side session comparison (B3)

From Session Detail overflow → "Compare with…" → session picker (same vehicle, compatible channel set). Opens a comparison view:
- Shared time axis (aligned to T=0 from session start, or to a user-defined sync event like WOT entry).
- Each session's trace rendered in a distinct color from a per-session color palette.
- Synchronized cursor moves across all compared sessions simultaneously.
- Summary delta row: for key channels, shows mean A vs. mean B and the difference.

**Acceptance:**
- [ ] At least two sessions' traces visible on the same chart axis simultaneously, color-coded.
- [ ] Cursor readout bar shows values for ALL compared sessions at cursor timestamp.

---

## 10. Functional requirements — diagnostics

### 10.1 DTC read/clear + freeze frame (C1 — unchanged from v1.0)

### 10.2 Mode $06 / I-M readiness monitors (C2)

A "Monitors" section in Session Detail (or as a standalone Diagnostics sub-screen under Garage → Vehicle Detail):
- Reads OBD Mode $05 and $06 on-board monitor test results: component ID, test ID, min value, max value, measured value, pass/fail status.
- Displays per-monitor status as a list with colored status chips (PASS / FAIL / NO TEST).
- Shows overall emissions readiness count (X of 8 monitors ready).
- Stored in `OBDMonitor` table per session.

**Acceptance:**
- [ ] Mode $06 results displayed per-component after a session, stored in Room, browsable offline.

### 10.3 Plain-language severity framing (C3)

Every DTC and ThresholdRule breach surfaced in the app follows a three-part structure (FIXD pattern):
1. **Meaning** — "What this means: your short-term fuel trim on Bank 1 has been running significantly lean."
2. **Consequence of continued driving** — "Risk: continued lean operation can cause misfires, catalytic converter damage, or engine hesitation. For a drift/performance car, lean conditions at WOT are a tuning concern."
3. **Next step** — "Check: intake boots for cracks, MAF sensor output, fuel pressure at idle, vacuum lines."

These three fields are embedded in each DTC description (from a bundled DTC database with descriptions) and in each `ThresholdRule`'s `explanationHigh/Low` fields. The UI renders them as an expandable card.

### 10.4 Issue Forecast — predictive statistical insight engine (C4)

The user's favorite feature from the competitive research: **"HUGE POTENTIAL AND I LIKE STATISTICS."** This is a genuine differentiator — no consumer OBD app does this with real statistical rigor.

#### How it works

**Step 1 — Session summary computation (`:core:forecast`, triggered on session close):**

For each session, compute per-PID per-operating-state statistics and write to `SessionSummary`:
- Classify each reading into `IDLE | CRUISE | WOT | COLD | WARM` using the operating-state classifier (same as the rules engine).
- For each `(pid, operatingState)` bucket with ≥ 20 samples: compute `mean`, `p25`, `p75`, `p90`.
- Store in `SessionSummary` alongside `sessionStartedAt` for the time axis.

**Step 2 — Trend detection (`:core:forecast`, run when vehicle has ≥ 6 sessions):**

For each `(vehicleId, pid, operatingState)` with ≥ 6 data points in `SessionSummary`:

a. **Linear regression on session means over time:**
   - Slope (Δvalue/session), R² coefficient.
   - If |slope| exceeds a minimum threshold AND R² > 0.60: flag as `TRENDING_WARN` (approaching threshold) or `TRENDING_ALARM` (projected breach within 10 sessions).
   - **Projection:** if a `ThresholdRule` exists for this PID + operatingState, compute `projectedBreachSession` = sessions-until-threshold / slope. Report as "approximately N sessions."

b. **CUSUM (Cumulative Sum Control Chart) drift detection:**
   - Compute a reference mean (first 5 sessions' average as the baseline — or the user's manually set baseline).
   - Track the CUSUM statistic. If it exceeds the control limit (h = 5σ is a standard choice): flag as `STEP_CHANGE` — "a step change was detected after session [N] (e.g., after your oil change on [date])."
   - This is especially valuable for catching sudden changes coinciding with service events.

c. **Recovery detection:**
   - If a previously flagged insight's trend has reversed toward baseline over the last 3 sessions: generate a `STABLE_RECOVERY` insight.

**Step 3 — Insight generation:**

Persist `ForecastInsight` rows. Generate a human-readable `message` using templates that include:
- The channel name in plain language (not "PID 0x06" — "Short-term fuel trim, Bank 1").
- The observed slope in engineering units (e.g., "+0.8%/session").
- The number of sessions used (e.g., "over the last 8 sessions").
- The projected breach (e.g., "approximately 5 sessions away from the caution threshold of +10%").

**Step 4 — Surface in Trends tab:**

A dedicated "Insights" section in the Trends tab, positioned above the metric tiles. Each insight renders as a card:
- Left: a small sparkline of the last N session means for this PID/state, with a trend line and a horizontal threshold reference line.
- Right: the message text + a severity chip (Info / Caution / Alarm).
- Bottom: "Dismiss" and "View channel history" actions.

**Minimum data honesty:**
- Below 6 sessions: "Keep recording — Insights requires at least 6 sessions to detect trends."
- Below 12 sessions: show insights with a "Based on limited data" qualifier.
- Under-sampled cells: never generate an insight from SessionSummary rows with sampleCount < 20.

**Acceptance:**
- [ ] SessionSummary is populated on session close without blocking the UI thread.
- [ ] A regression-based TRENDING_WARN insight is generated after ≥ 6 sessions for a PID where the trend is statistically significant (R² > 0.60, slope meaningful).
- [ ] A CUSUM STEP_CHANGE insight fires when a clear baseline shift is detected.
- [ ] All insights display a sparkline + projected breach + dismissable.
- [ ] No insights shown with < 6 sessions; "insufficient data" message shown instead.

---

## 11. Functional requirements — maintenance & ownership

### 11.1 Service history timeline (D1)

Per-vehicle Service History accessible from Garage → Vehicle Detail → Service section.

**UI (CARFAX timeline pattern):**
- Chronological list of `ServiceRecord` rows, most recent first, grouped by year.
- Each row shows: type icon + label, date, odometer (if logged), shop (if logged), cost (if logged), attachment indicator.
- "Add service" FAB in this view.
- **Add/Edit Service Record form:** date picker, odometer (with "sync from last session" option), type selector, shop name, cost, notes, attachment picker (photo/camera/PDF scan).

**PDF scan (D3):** the attachment picker includes a "Scan receipt" option using the device camera — captures an image and saves as a PDF to app-private storage, storing the URI in `Attachment`. Use Android `CameraX` + `PdfDocument` for the PDF conversion; this is lightweight and has no external dependency.

### 11.2 Service reminders (D2)

Per-vehicle reminders accessible from the Service History view and from Garage cards.

- Each `ServiceReminder` defines an interval: by date (e.g. every 12 months), by odometer (e.g. every 5,000 km), or both (whichever comes first).
- Odometer is pulled from the most recent Session's recorded vehicle-speed-derived estimate or manually entered.
- Upcoming reminder chips appear on the Garage vehicle card (e.g. "Oil change due in 340 km").
- Android `AlarmManager` or `WorkManager` schedules a notification N days before the due date (user-configurable lead time, default 7 days). Requires `POST_NOTIFICATIONS` permission.
- When a ServiceRecord of the matching type is saved, its corresponding reminder's `lastServiceDate` / `lastServiceOdometer` updates and `nextDue*` recalculates.

---

## 12. Functional requirements — spec store (alignment & suspension)

### 12.1 Alignment spec block (E2) — dated revisions

Accessible from Garage → Vehicle Detail → Specs → Alignment tab.

**UI:**
- Revision list, most recent first. Each revision shows: effective date, front/rear camber, front/rear toe, caster. Tap = full detail.
- "Add revision" → form with fields:

| Field | Unit | Hint / typical drift range |
|---|---|---|
| Front camber | degrees (negative = camber-in) | −3° to −6° for drift |
| Rear camber | degrees | −1° to −3° |
| Front toe | degrees (+ = toe-in) | slight toe-out (−0.1° to −0.3°) |
| Rear toe | degrees | slight toe-in (+0.1° to +0.3°) |
| Front caster | degrees | +6° to +8° for drift |
| Effective date | date picker | defaults to today |
| Notes | free text | e.g. "Track day setup at TWS" |

- Min/max hints show on focus (Haltech Connect pattern). Values outside the drift-typical range are not blocked but shown with an amber advisory.
- **Never overwrite an existing revision** — always insert a new row (append-only history).

**Session cross-link (E5):**
- When recording begins, the app snapshots `AlignmentSpec.id` (the most recent revision for the active vehicle) and stores it in `Session.alignmentSpecId`.
- In Session Detail header: a tappable "Alignment" chip shows "−5° F / −2° R · 7.3° caster" (abbreviated). Tapping opens the full AlignmentSpec revision detail.
- In Alignment revision detail: a "Sessions recorded at this spec" list shows all sessions that reference this revision ID — directly linking data to setup.
- In Chart Explorer: a toolbar option "Show spec changes" toggles vertical markers at timestamps where, across the session history, the spec revision changed for this vehicle.

### 12.2 Suspension spec block (E3) — dated revisions

Same revision model as alignment. Fields:

| Field | Unit |
|---|---|
| Front spring rate | kg/mm (or lbf/in, per units setting) |
| Rear spring rate | kg/mm |
| Front ride height | mm from ground |
| Rear ride height | mm from ground |
| Front tire | width/profile/rim (e.g. 225/40/17) |
| Rear tire | width/profile/rim |
| Front wheel offset | mm |
| Rear wheel offset | mm |
| Front spacer | mm (0 if none) |
| Rear spacer | mm (0 if none) |
| Effective date | date |
| Notes | free text |

Session cross-link identical to alignment: `Session.suspensionSpecId` → `SuspensionSpec.id`.

### 12.3 Custom fields (E1)

Under Vehicle Detail → Specs → Custom, the user can add arbitrary key-value fields with an icon (Vehicle Service Manager pattern):
- Label (e.g. "Differential ratio", "Flywheel", "Clutch brand").
- Icon from a curated set of Material Symbols relevant to automotive (gear, wrench, oil-drop, tire, brake, caliper, bolt, etc.).
- Value (free text).
- Sort order (drag to reorder).

Custom fields appear in the vehicle detail card and in the exportable build sheet.

---

## 13. Functional requirements — build documentation

### 13.1 Build log (F1)

Accessible from Garage → Vehicle Detail → Build tab.

**IA (Track My Mods pattern):**
Three top-level tabs within the Build surface: **Modifications · Expenses · Events**.

- **Modifications:** STEERING / WHEELS / SUSPENSION / ENGINE / EXHAUST / BRAKE / DRIVETRAIN / ELECTRONIC / EXTERIOR / INTERIOR / OTHER. Each entry = a `BuildEntry` with `group`, `status` (INSTALLED / PLANNED / REMOVED), `name`, part number, vendor URL, cost, installed date, notes, attachments.
- **Expenses:** SERVICE / REPAIR / FUEL / INSURANCE / REGISTRATION / INSPECTION / OTHER — backed by the same `BuildEntry` table with a separate group namespace (or the `ServiceRecord` table for service-type entries).
- **Events:** TRACK_DAY / MEET / SHOW / COMPETITION / OTHER — simple date + notes + optional photo.

**Status toggle:** each BuildEntry has an INSTALLED / PLANNED toggle (the "Future / Completed" pattern). PLANNED entries are the F6 wishlist.

**Stats rollup:** at the top of the Build tab, a summary row: "X installed · Y planned · Total spent: $Z." Per-group cost rollup when a group is expanded.

**Acceptance:**
- [ ] Build entries grouped and sortable by status and group.
- [ ] Cost total updates correctly as entries are added/edited.
- [ ] A "planned" entry can be promoted to "installed" with a tap + date confirmation.

### 13.2 System-grouped build sheet (F2)

The build sheet is an **export-ready structured view** of the vehicle's current installed configuration, organized by system. Accessible from Vehicle Detail → overflow → "Build Sheet." Systems match the drift-build-sheet model from the competitive research:

- **Steering:** all STEERING-group BuildEntries (angle adapters, tie rods, caster arms, endlinks, rack…)
- **Wheels & Tires:** all WHEELS-group entries + current SuspensionSpec tire/offset data
- **Suspension:** all SUSPENSION-group entries + current SuspensionSpec spring-rate/ride-height data
- **Alignment:** current AlignmentSpec revision (camber, toe, caster)
- **Drivetrain:** all DRIVETRAIN-group entries (differential, driveshaft, axles, LSD…)
- **Engine:** all ENGINE-group entries
- **Exhaust / Brake / Other:** respective groups

The build sheet view is the data backing for F4 (header) and F5 (export).

### 13.3 Parts list (F3)

Within any BuildEntry that has a `vendorUrl` + `costCents`, the build sheet renders a parts list row: **Part name | Vendor link | Price**. At the bottom of the build sheet: **Total build cost** (sum of all INSTALLED entries with costs).

### 13.4 Vehicle gallery + spec header (F4)

Vehicle Detail → Gallery: a photo grid of `GalleryItem` rows, tappable for full-screen with caption. Photos added from camera or library.

Build sheet header (shown at the top of F2 and F5):
- Vehicle photo (or a placeholder silhouette if none).
- Make / Model / Year / Engine code.
- Claimed/dyno-verified power (from `Vehicle.horsepower` field).
- Driving style (from `Vehicle.drivingStyle`).
- Custom fields (E1) in a compact chip row.

### 13.5 Shareable build sheet export + QR (F5)

From Build Sheet view → overflow → "Export & Share":

1. **Generate PDF:** use Android `PdfDocument` API to render the build sheet (header + system-grouped parts list + alignment spec + suspension spec + custom fields) as a formatted, printable PDF. Write to app-private cache; share via the Android Share Sheet (email, messaging, Drive, etc.).

2. **Generate QR code:** encode a compact JSON payload of the build sheet into a QR code (ZXing Android Embedded). The QR can be scanned by another instance of the app (which renders a read-only build sheet view) or photographed for car shows (AutoModList pattern). V1: QR payload is the full JSON, readable in-app only. Future: a hosted page URL (requires a backend, explicitly out of v1 scope).

**Acceptance:**
- [ ] A formatted PDF of the build sheet is shareable via the Share Sheet.
- [ ] A QR code is generated and displayable on-screen (and exportable as an image).
- [ ] Both outputs are generated locally with no network call.

### 13.6 Wishlist / planned mods (F6)

The PLANNED status on `BuildEntry` rows IS the wishlist. No separate feature needed — it falls naturally from F1's Future↔Installed toggle. Present it as a filtered "Wish List" view within the Modifications tab (filter chip: "Planned").

---

## 14. UI/UX specification (updated from v1.0)

### 14.1 Updated information architecture

The core **4-tab bottom navigation bar** is preserved. However, **Vehicle Detail** is now rich enough to be a major secondary surface, and a new **Live View** screen exists as a drill-down from the Sessions recording state.

```
ROOT (NavigationSuiteScaffold)
├── ① GARAGE  (start destination)
│     • Vehicle cards (active vehicle highlighted)
│     • Dongle/connection status chip per card
│     • [+ Add vehicle] → Guided Setup Wizard (G4)
│     └── VEHICLE DETAIL (secondary — now rich, scrollable with section cards)
│           ├─ Hero: photo + spec header (power, style, custom-field chips)
│           ├─ Quick actions: [Connect / Live →] [Record →] [Build Sheet →]
│           ├─ Service section (upcoming reminders + last 2 records → "See all")
│           │    └── SERVICE HISTORY (secondary) → Add/Edit Service Record
│           ├─ Specs section (current alignment + suspension summary → "See all")
│           │    ├── ALIGNMENT SPEC HISTORY (secondary) → Add Revision
│           │    └── SUSPENSION SPEC HISTORY (secondary) → Add Revision
│           ├─ Build section (installed count, total cost → "See all")
│           │    └── BUILD LOG (secondary) — Mods/Expenses/Events tabs
│           │         └── BUILD SHEET → Export & Share
│           ├─ Gallery section (first 4 photos → "See all")
│           │    └── GALLERY (secondary)
│           ├─ Custom fields section
│           └─ Vehicle Settings (threshold rules, connection profile, profile edit)
│
├── ② SESSIONS   ← "Record" extended FAB
│     • Recording-in-progress banner (when active) with [Live View] and [Bookmark] taps
│     • Chronological session library (grouped by date)
│     • Filter chips: [All cars ▾] [GPS] [DTCs] [Date ▾]
│     └── LIVE VIEW (secondary — during or outside recording)
│           • Segmented control: [Tiles] [Gauges] [Graph]
│           • Gauge editor (press-hold a gauge)
│     └── SESSION DETAIL (secondary — hero transition from card)
│           ├─ Persistent summary header (car, date, duration, headline stats)
│           ├─ Spec context chips (alignment + suspension at time of session) (E5)
│           ├─ [Explore Charts] → CHART EXPLORER (with map panel if GPS available)
│           ├─ [Diagnostics] → DTC + Freeze Frame + Mode $06 Monitors
│           ├─ [Compare] → SESSION COMPARE (B3)
│           └─ Overflow: Export CSV, Rename, Delete, Share
│
├── ③ TRENDS
│     • "Insights" section at top — Issue Forecast cards (C4)
│     • Per-vehicle health tiles → trend chart → raw detail
│     • Segmented time selector: Week / Month / 6-month
│
└── ④ SETTINGS
      • Connection / dongle management
      • Recording (GPS toggle, channel set, cadence)
      • Units (metric / imperial)
      • Appearance (dark/light, dynamic color toggle)
      • Data & export
      • About / diagnostics
```

### 14.2 Session Detail — spec context (E5)

The persistent summary header now includes a spec-context chip row below the headline stats:

```
[BMW E92 · Mar 14 · 42 min]      <- title / subtitle
RPM 6,240  Load 94%  MAF 285 g/s <- headline stats in tabular font
[−5° F / −2° R caster 7.3°] [18k / 10k springs] <- spec chips (tappable)
```

Tapping a spec chip opens a detail bottom sheet showing the full AlignmentSpec or SuspensionSpec revision and a "Sessions at this spec" list.

### 14.3 Vehicle Detail — design approach

Given the expanded feature surface, Vehicle Detail is a **scrollable screen with clearly separated section cards** (not a sub-tab bar — too heavy on a phone). Each section card has:
- A header row: section title + "See all" text button (navigates to the full list view).
- A compact preview: 2–3 items or a summary stat.
- An "Add" button in the card footer for quick-add without leaving Vehicle Detail.

This is the CARFAX Car Care card-scroll pattern, which handles many feature areas without overwhelming the user.

### 14.4 Visual identity, typography, motion

*(Unchanged from PRD v1.0 — Material 3 dark-default, tone-based surfaces, JetBrains/Roboto Mono for data, display face for headings, shared-element hero transitions, selective Expressive motion.)*

---

## 15. Development & testing strategy

*(Unchanged from PRD v1.0 — four emulator layers, MockDataSource/ReplayDataSource, Ircama ELM327-emulator, obd_dictionary snapshots.)*

**New in v2.0:** add synthetic fixtures for the new tables:
- A seeded `AlignmentSpec` revision history with 3 revisions for the E46 (so spec trend views have data from day one).
- A seeded `ServiceRecord` history with 5 oil-change + 2 alignment records.
- A seeded `BuildEntry` set for the E46 (representing the M54 build — angle kit, coilovers, LSD).
- Synthetic `SessionSummary` rows spanning 10 sessions with a gently trending STFT mean to exercise the Issue Forecast engine without a real car.

---

## 16. Build phases (revised — 5 phases)

Phase sequencing: ship the moat first (analytical edge), then add the ownership/spec layer (practical value), then the build documentation (enthusiast identity), then predictive intelligence and stretch.

### Phase 0 — Foundations
Module skeleton; `NavigationSuiteScaffold` + 4-tab shell; Material Theme Builder dark scheme; two-font typography; `Shapes`; Room (all tables DDL, no UI yet); `VehicleDataSource` interface + `MockDataSource`; vehicle seed profiles (E46, E92 N54, VQ35, Lexus IS).

*Done when:* shell navigates, dark theme reads "instrument cluster," placeholder numerics use the tabular font, and Room migrations apply cleanly.

### Phase 1 — Record → Review core (minimum lovable product)
`Elm327DataSource` + init + polling (validated against Ircama emulator); Record FAB + connecting → recording (foreground service `connectedDevice` + optional GPS `location` + notification + banner with Bookmark button); incremental persistence; session library with vehicle filter + search; session detail with persistent summary header + spec-context chips (E5, passive — just show whatever is in the FK); Garage with multi-vehicle cards + active switching + connection profiles (G2); Guided setup wizard (G4); DTC + freeze frame (C1); CSV export.

*Done when:* user can pair, record a drive, find/open it, see spec chips (blank if no spec entered). An induced disconnect recovers cleanly. This is the M.V.P.

### Phase 2 — The Moat + State Hardening
**Chart Explorer:** synchronized multi-chart cursor (custom build — prototype this first to de-risk); linked-region zoom; multi-axis time-series; scatter with color-as-third-dim; threshold-banded charts; RPM×load heatmap; LTTB downsampling. **Session Detail:** GPS map panel (OSMDroid) linked to cursor (B2); in-log bookmark markers (B1). **Then harden every state:** empty/loading/error/recording for all data surfaces, specific ELM327 failure messaging + troubleshooting + recovery. Induced fault testing.

*Done when:* the full chart suite works on a replayed session log; the map cursor is synchronized; a simulated dongle disconnect during recording recovers with no data loss. This is the make-or-break phase.

### Phase 3 — Ownership + Spec Layer
Service history timeline + Add/Edit (D1); receipt/photo/PDF scan attachment (D3); service reminders + WorkManager notifications (D2); alignment spec block with dated revisions (E2); suspension spec block (E3); custom fields (E1); spec↔session cross-link write (E5 — record FK at session start) + read (E5 — spec chips in detail + "sessions at this spec" list). Also: Mode $06 monitors (C2); plain-language severity framing baked into DTC descriptions and ThresholdRule explanations (C3); live view multi-representation (A1) + gauge editor (A2) + push-button tiles (A3) + alarms (A5).

*Done when:* owner can record a session with the E46's current alignment spec referenced, open the session, and tap the spec chip to see the alignment. Oil change reminder fires the day before it's due. Gauge editor saves a dashboard layout.

### Phase 4 — Build Documentation + Issue Forecast + Comparison
Build log with TMM IA (F1); system-grouped build sheet view (F2); parts list + cost rollups (F3); vehicle gallery + spec header (F4); shareable build-sheet PDF + QR (F5); wishlist (F6 — falls from F1). Issue Forecast engine — `SessionSummary` computation on session close; linear regression + CUSUM per (vehicleId, pid, operatingState); `ForecastInsight` generation + Trends tab Insights section (C4). Side-by-side session comparison (B3). Auto-record dependent PIDs (G3).

*Done when:* a complete E46 build sheet is exportable as a PDF and shareable via Share Sheet; a TRENDING_WARN insight fires correctly against 10 synthetic SessionSummary rows (fixture test); a side-by-side comparison of two WOT sessions is visible with a synchronized cursor.

### Phase 5 — Stretch + ECUMaster CAN (parallel track)
Material 3 Expressive polish (isolated, experimental). ECUMaster CAN data source: raw-CAN listener (`core:can`), EMU stream at base ID 0x600 Little-Endian per EMU PRO Manual, reference `designer2k2/EMUcan` for byte offsets + flag enums (H1, H2); optional serial-stream path (H3); `.canx`/DBC channel import (H4).

*ECUMaster branch milestone:* validate a recorded CAN capture from an EMU Black (or a synthetic replay of the EMU frame format) before writing hardware-facing code.

---

## 17. Open decisions

1. **Lexus IS engine/generation** — needed to finalize its profile and tubo/NA rules. *[ASSUMPTION: NA V6 on CAN until confirmed.]*
2. **Navigation library** — *[ASSUMPTION: Navigation Compose 2.9.x.]* Nav3 (1.0.0) is the forward-looking alternative.
3. **Issue Forecast baseline** — should the baseline mean be computed from the first 5 sessions (auto) or manually set by the user? *[ASSUMPTION: auto, with a "reset baseline" option in the insight card.]*
4. **Session GPS toggle default** — on (richer Session Detail) vs. off (battery). *[ASSUMPTION: ON by default, with a visible toggle in the recording pre-flight bottom sheet and in Settings.]*
5. **Map library** — OSMDroid (offline, no API key) vs. Google Maps SDK (better UX, requires API key + billing). *[ASSUMPTION: OSMDroid. Switch to Google Maps only if tile quality is unacceptable in testing.]*
6. **PDF export quality** — Android `PdfDocument` (built-in, basic) vs. iTextPDF (rich layout, Apache 2.0 Community / commercial license distinction). *[ASSUMPTION: Android PdfDocument for v1. Upgrade to iText if layout quality is inadequate.]*
7. **App name / brand / package id** — TBD.
8. **min SDK** — *[ASSUMPTION: 26.]*

---

## 18. Non-functional requirements

*(Unchanged from v1.0, with additions.)*

- **Reliability:** no data loss on crash/power-off (incremental persistence + GPS batch writes); graceful recovery from adapter failures.
- **Performance:** smooth zoom/pan on large sessions (LTTB); allocation-free animation; Issue Forecast computed off main thread (Dispatchers.Default); SessionSummary writes on Dispatchers.IO post-session.
- **Offline-first:** all features including maps (OSMDroid tiles pre-cached or downloaded) work without network.
- **Privacy:** all data local; no telemetry, accounts, or network calls in v1-v4. Export is user-initiated. Location data never leaves the device.
- **Accessibility:** WCAG contrast, colorblind-safe chart palettes, 48dp tap targets, content descriptions.
- **Maintainability:** profiles/rules/thresholds as data; strict module boundaries; ViewModels free of IO deps; Issue Forecast engine unit-testable with in-memory SessionSummary fixtures.

---

## Appendix A — Limp-mode diagnostic channel set
*(Unchanged from v1.0 — see Section 15 of PRD v1.0.)*

## Appendix B — Alignment spec typical ranges (for wizard hints)

Drift-optimized ranges (source: SLRspeed, Supashock, community tuner references):

| Spec | Street | Drift typical | Drift aggressive |
|---|---|---|---|
| Front camber | −0.5° to −1.5° | −3° to −5° | −5° to −7° |
| Rear camber | −0.5° to −1.5° | −1° to −3° | −3° to −4° |
| Front toe | 0 to slight toe-in | slight toe-out (−0.1° to −0.3°) | toe-out to taste |
| Rear toe | slight toe-in | +0.1° to +0.3° toe-in | +0.3° to +0.5° |
| Front caster | +3° to +5° | +6° to +8° | +7° to +10° |

Values outside the "drift aggressive" range shown with amber advisory; never blocked.

## Appendix C — ECUMaster CAN stream reference (for H1-H2 implementation)

Base ID: **0x600** (default, user-configurable). Bus speed: **500 kbps** (EMU PRO CAN1 = 1 Mbps). Endianness: **Little-Endian**. Frame layout per EMU PRO Manual v1.1 (also matches EMU Black):

| Frame ID | Byte offsets | Key channels |
|---|---|---|
| 0x600 | 0-1: RPM (u16); 2: TPS (u8 ×0.5%); 3: IAT (s8 °C); 4-5: MAP (u16 kPa); 6-7: inj PW | RPM, TPS, IAT, MAP (boost), inj pulse width |
| 0x602 | 0: veh speed (u8); 1: baro; 2: oil temp (s8); 3-4: oil pressure (u16 ×1/16 bar); 5-6: fuel pressure; 7-8: CLT (s16) | Speed, baro, oil/fuel pressure, CLT |
| 0x603 | 0: ign advance (s8 ×0.5°); 1: dwell; 2: lambda (u8 ×1/128); 3-4: EGT1; 5-6: EGT2 | Timing, dwell, wideband lambda, EGT |
| 0x604 | 0: gear; 1: ECU temp; 2-3: battery (u16 ×0.01V); 4: Error/CEL bitfield; 5: ethanol% | Gear, battery, knock/error flags, ethanol |

Error/CEL bitfield (from `EMUcan.h`): `ERR_CLT=bit0, ERR_IAT=bit1, ERR_MAP=bit2, ERR_WBO=bit3, EGT_ALARM=bit6, KNOCKING=bit7, FFSENSOR=bit8, ERR_DBW=bit9, ERR_FPR=bit10`.

Reference implementations: `designer2k2/EMUcan` (C++/Arduino, GPL-3.0), `damtrx/Real-Dash-CAN-Stream-XML-for-EMU-Black` (RealDash Android), `valtsu23/DIY-Emu-Black-Dash` (Python/MCP2515).