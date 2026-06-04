# Tasks — EasyOBD (PRD v2.0)

## Phase 0 — Foundations ✅ COMPLETE

## Design System Redesign (Instrument Cluster Skin) ✅ COMPLETE

- [x] T-038–T-042: Design system foundation (Color, Type, Theme, NotchedPanel, StatusDot/Pill/Telltale, MetricReadout) ✅
- [x] T-053–T-058: Shared components (SectionLabel, AngularToggle, SegmentedControl, PrimaryButton, GhostButton, DoorwayCard, SectionLabel) ✅
- [x] T-059: Archivo downloadable font ✅
- [x] T-060–T-064: Chart Explorer rebuild (angular toggles, threshold bands, cursor overlay, y-axis labels, toolbar) ✅
- [x] T-065–T-072: Screen polish (Garage, Sessions, Recording, Channel Set, DTC, Trends, Session Detail, Settings) ✅

## Phase 1 — Record→Review Core (remaining)

### Connection & Setup
- [ ] T-073 — Per-vehicle connection profiles (G2)
  Done when: `ConnectionProfile` entity/DAO exists; profiles editable per-vehicle in Settings; RecordingManager uses profile for adapter config
- [ ] T-074 — Guided per-vehicle setup wizard (G4)
  Done when: 4-step wizard (Identity → Adapter → Channel Set → Specs) rendered; pre-seeded templates for E46/E92/350Z/IS; adapter test connection works
- [ ] T-075 — Auto-record dependent PIDs (G3)
  Done when: PID dependency map in VehicleProfile JSON; adding primary PID auto-includes dependents silently in session channel set

### Spec Cross-Links (Phase 1 — passive)
- [ ] T-076 — Session.alignmentSpecId + suspensionSpecId wiring (E5 passive)
  Done when: RecordingManager snapshots latest AlignmentSpec/SuspensionSpec IDs at session start; FKs stored in Session row; spec chips shown in Session Detail (blank if null)

## Phase 2 — The Moat (remaining)

### GPS + Map (B2)
- [ ] T-077 — GpsPoint Room table + DAO
  Done when: Entity, DAO (insert batch, getBySessionId), migration, and Room DDL pass
- [ ] T-078 — GPS logging in foreground service
  Done when: FusedLocationProviderClient subscribes during recording; GpsPoint rows batched to Room; toggleable in Settings; foreground service type includes location when enabled
- [ ] T-079 — OSMDroid map panel in Chart Explorer
  Done when: OSMDroid dependency added; map renders GPS track polyline; color-encoded by selected channel; linked cursor (drag chart → map marker moves; tap map → chart cursor moves)
- [ ] T-080 — Raw-value readout bar at cursor
  Done when: All channel values at cursor timestamp shown in readout panel below cursor readout

### Bookmarks (B1)
- [ ] T-081 — In-log bookmark insertion
  Done when: Bookmark push-button in recording banner/FAB; inserts BOOKMARK pseudo-PID Reading row; optional quick-label bottom sheet
- [ ] T-082 — Bookmark markers in charts
  Done when: BOOKMARK rows rendered as vertical dashed lines in Chart Explorer; tapping shows label + values at timestamp; listed in Session Detail "Session events" section

### Chart additions
- [ ] T-083 — RPM×load heatmap chart
  Done when: Custom Compose heatmap renders RPM (x) vs Load (y) with cell color = dwell count; LTTD decimated; grey for under-sampled cells
- [ ] T-084 — State hardening pass
  Done when: Every screen has loading/error/empty state; ELM327 failure maps to specific messages; induced disconnect recovers with no data loss

## Phase 3 — Ownership + Spec Layer

### New modules (scaffold)
- [ ] T-085 — `:feature:vehicledetail` module scaffold
  Done when: Module wired (build.gradle.kts, settings.gradle, Hilt); navigable from Garage
- [ ] T-086 — `:feature:maintenance` module scaffold
  Done when: Module wired; ServiceRecord/ServiceReminder/Attachment entities in Room
- [ ] T-087 — `:feature:specs` module scaffold
  Done when: Module wired; AlignmentSpec/SuspensionSpec/CustomVehicleField entities in Room
- [ ] T-088 — `:feature:liveview` module scaffold
  Done when: Module wired; GaugeDashboard/GaugeTile entities in Room
- [ ] T-089 — `:core:forecast` module scaffold
  Done when: Module wired; SessionSummary entity in Room; computation logic stubbed

### Room tables (DDL)
- [ ] T-090 — New Room tables migration
  Done when: GaugeDashboard, GaugeTile, ServiceRecord, ServiceReminder, Attachment, AlignmentSpec, SuspensionSpec, CustomVehicleField, OBDMonitor, SessionSummary tables created with indexes; migration passes; build succeeds

### Maintenance (D1-D3)
- [ ] T-091 — Service history timeline (D1)
  Done when: Chronological ServiceRecord list with type icon, date, odometer, cost; Add/Edit form with date picker, type selector; "see all" → full history
- [ ] T-092 — Service reminders + notifications (D2)
  Done when: ServiceReminder rows with date/odometer intervals; upcoming reminders on Garage card; WorkManager schedules notification N days before due; reminder resets on matching ServiceRecord save
- [ ] T-093 — Receipt/photo/PDF attachments (D3)
  Done when: Attachment entity stores URI to app-private file; CameraX receipt scan to PDF; photo gallery picker; attachments listed on ServiceRecord detail

### Spec Store (E1-E5)
- [ ] T-094 — Alignment spec block (E2)
  Done when: Revision list with effective date; Add revision form (camber, toe, caster); append-only (never UPDATE); revision detail view
- [ ] T-095 — Suspension spec block (E3)
  Done when: Same as alignment for suspension fields (spring rates, ride height, tire/offset specs); append-only revision log
- [ ] T-096 — Custom fields (E1)
  Done when: Key-value pairs with Material Symbol icons; drag-to-reorder; displayed in Vehicle Detail
- [ ] T-097 — Spec↔session cross-link active (E5)
  Done when: Tappable spec chips in Session Detail header; "Sessions at this spec" list in spec revision detail; spec-change markers in Chart Explorer

### Diagnostics (C2, C3)
- [ ] T-098 — Mode $06 / I-M readiness monitors (C2)
  Done when: OBDMonitor rows read during session; per-monitor list with PASS/FAIL/NO_TEST chips; overall readiness count displayed
- [ ] T-099 — Plain-language severity framing (C3)
  Done when: DTC descriptions and ThresholdRule explanations structured as Meaning/Consequence/Next Step; expandable card UI rendering all three parts

### Live Monitoring (A1-A5)
- [ ] T-100 — Multi-representation live view (A1)
  Done when: Tiles/Gauges/Graph segmented control; all three use same Flow<Reading>; switching modes doesn't affect session recording
- [ ] T-101 — Gauge editor (A2)
  Done when: Press-hold opens bottom sheet; PID selector, display type, size, min/max, alarm thresholds; auto-saves to GaugeDashboard
- [ ] T-102 — Push-button tiles (A3)
  Done when: Tile configured as push-button; RESET_TRIP resets accumulators; TOGGLE_LOG starts/stops recording
- [ ] T-103 — Per-channel alarms (A5)
  Done when: GaugeTile alarmLow/alarmHigh; pulse red + haptic on breach; suppressed when operating-state gate invalid

## Phase 4 — Build Documentation + Issue Forecast + Comparison

### Build Documentation (F1-F6)
- [ ] T-104 — `:feature:buildlog` module scaffold
  Done when: Module wired; BuildEntry/GalleryItem entities + FTS5 in Room
- [ ] T-105 — Build log with TMM IA (F1)
  Done when: Modifications/Expenses/Events tabs; BuildEntry list grouped by system; INSTALLED/PLANNED/REMOVED status; Add/Edit form; wishlist via PLANNED filter
- [ ] T-106 — System-grouped build sheet (F2)
  Done when: Installed config organized by Steering/Wheels/Suspension/Drivetrain/Engine/Exhaust/Brake; pulls from BuildEntry + current spec revisions
- [ ] T-107 — Parts list + cost rollups (F3)
  Done when: Vendor URL + cost per entry; total build cost sum; per-group cost rollup
- [ ] T-108 — Vehicle gallery + spec header (F4)
  Done when: GalleryItem grid; full-screen with caption; spec header shows make/model/power/style/custom-field chips
- [ ] T-109 — Shareable PDF + QR export (F5)
  Done when: Build sheet → Android PdfDocument PDF; share via Share Sheet; QR code (ZXing) encodes compact build-sheet JSON payload

### Issue Forecast (C4)
- [ ] T-110 — SessionSummary computation on session close
  Done when: Per-PID per-operating-state statistics (mean, p25, p75, p90) computed on Dispatchers.Default and written to Room on session close; ≥20 sample threshold enforced
- [ ] T-111 — Linear regression trend detection
  Done when: slope and R² computed per (vehicleId, pid, operatingState) from ≥6 SessionSummary rows; TRENDING_WARN/ALARM flags when |slope| > threshold and R² > 0.60
- [ ] T-112 — CUSUM drift detection
  Done when: Reference mean from first 5 sessions; CUSUM statistic with h=5σ control limit; STEP_CHANGE flag on breach; recovery detection (STABLE_RECOVERY)
- [ ] T-113 — ForecastInsight generation + Trends UI
  Done when: Human-readable insight messages with projectedBreachSession; sparkline + threshold line; dismissable cards in Trends → Insights section; "insufficient data" messaging below 6 sessions

### Session Comparison (B3)
- [ ] T-114 — Side-by-side comparison view
  Done when: Session picker → shared time axis with per-session color palette; synchronized cursor across all compared sessions; summary delta row

## Phase 5 — Stretch + ECUMaster CAN (separate branch)

- [ ] T-115 — `:core:can` module scaffold
  Done when: Module wired on `feature/ecu-can` branch; ECUMaster CAN frame decoder stubbed
- [ ] T-116 — Raw-CAN listener + EMU stream decode (H1-H2)
  Done when: CAN bus listener at 500kbps; 0x600-0x604 frames decoded per EMU PRO Manual; output matches `designer2k2/EMUcan` reference
- [ ] T-117 — DBC/.canx import (H4)
  Done when: DBC file parser; channel mapping from DBC to VehicleDataSource canonical PIDs
