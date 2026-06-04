# Plan — EasyOBD (PRD v2.0)

> Derived from `PRD_v2.md`. Maps PRD phases to current state and action items.
> Previous grill: `.agent/grill/instrument-cluster-skin.md`

## Current state
Phase 0 (Foundations) complete. Phase 1 (Record→Review Core) ~80% complete. Design system redesign complete (all 10 screens re-skinned). Onboarding flow built. 63 tests pass.

## Phase mapping

### Phase 0 — Foundations ✅ COMPLETE
Module skeleton, NavigationSuiteScaffold + 4-tab shell, Material 3 dark theme, typography, Room (existing tables), VehicleDataSource + MockDataSource, vehicle seed profiles.

### Phase 1 — Record→Review Core (80% complete)
**Done:** Recording foreground service, session library, Session Detail with doorway cards + CSV export, Chart Explorer with cursor + threshold bands, DTC + freeze frame, Garage with vehicle cards, Channel Set, Settings, Rules, Trends, Onboarding, design system.

**Remaining Phase 1 items:**
- G2: Per-vehicle connection profiles as first-class objects
- G4: Guided per-vehicle setup wizard
- G3: Auto-record dependent PIDs
- E5 (passive): Session.alignmentSpecId + suspensionSpecId FKs populated (null until specs exist)
- State hardening: empty/loading/error for all remaining surfaces
- Induced-fault testing (ELM327 failure recovery)

### Phase 2 — The Moat + State Hardening (40% complete)
**Done:** Chart Explorer with synchronized multi-chart cursor, LTTB in ViewModel, threshold band fills, WOT markers, zoom state.

**Remaining Phase 2 items:**
- B2: GPS map panel (OSMDroid) linked to chart cursor
- B1: In-log bookmark markers
- Scatter chart with color-as-third-dimension
- RPM×load heatmap
- State hardening across all screens

### Phase 3 — Ownership + Spec Layer (0% complete)
- D1-D3: Service history timeline, reminders, receipt/photo/PDF attachments
- E1-E5: Alignment/suspension spec store, spec↔session cross-links
- C2: Mode $06 / I-M readiness monitors
- C3: Plain-language severity framing for DTCs and rule breaches
- A1-A5: Live monitoring (Tiles/Gauges/Graph), gauge editor, push-button tiles, alarms
- New modules: `:feature:vehicledetail`, `:feature:maintenance`, `:feature:specs`, `:feature:liveview`, `:core:forecast` (SessionSummary computation)
- New Room tables: GaugeDashboard, GaugeTile, ServiceRecord, ServiceReminder, Attachment, AlignmentSpec, SuspensionSpec, CustomVehicleField, OBDMonitor

### Phase 4 — Build Documentation + Issue Forecast + Comparison (0% complete)
- F1-F6: Build log, build sheet, parts list, gallery, shareable PDF + QR, wishlist
- C4: Issue Forecast engine (regression + CUSUM), ForecastInsight generation
- B3: Side-by-side session comparison
- G3: Auto-record dependent PIDs
- New modules: `:feature:buildlog`
- New Room tables: BuildEntry, GalleryItem, SessionSummary, ForecastInsight

### Phase 5 — Stretch + ECUMaster CAN (0% complete)
- Material 3 Expressive polish
- ECUMaster CAN data source: `:core:can`, raw-CAN listener, EMU stream decode
- Separate `feature/ecu-can` branch

## Next actions (priority order)

1. **Complete Phase 1 remaining** — Connection profiles (G2), guided setup wizard (G4), auto-record dependent PIDs (G3), spec FK wiring (E5-passive)
2. **Phase 2 — GPS map + bookmarks** — OSMDroid dependency, GpsPoint table, map panel in Chart Explorer, bookmark markers
3. **Phase 3 foundation** — Create new modules, new Room tables (DDL first, no UI), SessionSummary computation on session close
4. **Phase 3 screens** — VehicleDetail, Maintenance, Specs, LiveView
5. **Phase 4** — BuildLog, Issue Forecast engine, session comparison

## Not in scope (until phases above)
- ECUMaster CAN branch (Phase 5)
- Cloud sync / accounts / social
- LLM-powered analysis
- Parts store / commerce
- OEM/enhanced BMW module access

## Dependencies to add (when phases begin)
| Dependency | Phase | Purpose |
|---|---|---|
| OSMDroid | Phase 2 | GPS map panel |
| ZXing Android Embedded | Phase 4 | QR code generation |
| Android PdfDocument | Phase 4 | Build sheet PDF export (built-in, no dep) |
| Room FTS5 | Phase 3-4 | Full-text search on service records, build entries |

## References
- PRD v2.0: `PRD_v2.md`
- Design spec: `C:\Users\Kasim Alam\Downloads\EasyOBD-DesignGuide\EasyOBD Redesign.html`
- CLAUDE.md — operational notes, build command, known dead-ends
