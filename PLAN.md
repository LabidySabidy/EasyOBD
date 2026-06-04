# Plan — Design System Redesign (Instrument Cluster Skin)

> Reference: `C:\Users\Kasim Alam\Downloads\EasyOBD-DesignGuide\EasyOBD Redesign.html`
> Deep-dive: 2026-06-04 session — full diff of all 10 screens against design spec
> Previous grill: `.agent/grill/instrument-cluster-skin.md`

## Goal
Re-skin all 10 screens to exactly match the Instrument Cluster design spec — CSS pixel-level fidelity in Compose. Shared components first, then Chart Explorer (the moneymaker), then all remaining screens.

## State
Design system foundation (Color.kt, Type.kt, Theme.kt, NotchedPanel, StatusDot/Pill/TelltaleLabel, MetricReadout, NotchShape) already built with Instrument Cluster tokens. All 10 screens exist and use these components. The gap is layout, spacing, and widget-level fidelity — not a from-scratch build.

## Approach
Three phases:
1. **Phase A: Shared component polish** — enhance existing reusable components + add the few missing ones so every screen renders spec-faithfully without per-screen hacks.
2. **Phase B: Chart Explorer** — the biggest gap (45%→95%). Threshold bands, WOT markers, cursor polish, toolbar style, channel toggle chips, per-chart headers, area fills. Re-build to spec.
3. **Phase C: Screen-by-screen polish** — remaining 8 screens in priority order. Each is a small diff: layout adjustments, widget substitution, spacing fixes.

No new modules needed. No architectural changes. Zero test impact (UI-only changes). Existing screen state machines (loading/error/empty) preserved.

## Phase A — Shared component polish

### A.1 Angular toggle chip component
**What:** New `AngularToggle` composable matching CSS `.tog` class — sharp-corner chip (8dp radius) with color swatch square + label. Used by Chart Explorer (channel toggle) and bottom toolbar.
**Files:** `core/designsystem/component/AngularToggle.kt` (new)
**Done when:** `AngularToggle` renders swatch + label + selected/unselected states matching `.tog` / `.tog.on`

### A.2 Segmented control component
**What:** New `SegmentedControl` composable matching CSS `.seg` class — shared by Trends (Week/Month/6Month) and Settings (Metric/Imperial).
**Files:** `core/designsystem/component/SegmentedControl.kt` (new)
**Done when:** `SegmentedControl` renders equally-spaced segments with selected background + inset shadow

### A.3 Section label component
**What:** Extract the repeated section-label pattern into a named composable: uppercase mono label with trailing divider line. Used by every screen.
**Files:** `core/designsystem/component/SectionLabel.kt` (new)
**Done when:** `SectionLabel("text")` renders "TEXT —————————————————"

### A.4 NotchedPanel cut accent fix
**What:** The current amber diagonal line at the notch corner is sometimes clipped or off-position. Verify and fix so it renders exactly like CSS `.cut::after` — a 2px amber line rotated -45° at the top-right clip corner.
**Files:** `core/designsystem/component/NotchedPanel.kt` (edit)
**Done when:** Every NotchedPanel renders a visible amber diagonal at the notch corner

### A.5 Primary button style (amber gradient)
**What:** Extract spec's `.btn.btn-primary` into a reusable button style — amber gradient, lifted shadow, white inset highlight. Used by Connect & Record, Start Recording, Stop & Save.
**Files:** `core/designsystem/component/Buttons.kt` (new) or inline in NotchedPanel
**Done when:** `PrimaryButton("text")` renders specs' gradient amber button

### A.6 DoorwayCard component
**What:** Extract the repeating doorway-card pattern (used 4x in SessionDetailScreen) into a reusable composable — notched panel, telltale header row, sparkline/icon area, title + subtitle footer.
**Files:** `core/designsystem/component/DoorwayCard.kt` (new)
**Done when:** `DoorwayCard` replaces the 4 inline doorway cards in SessionDetailScreen

### A.7 Consume shared components in existing screens
**What:** Replace inline sections with new shared components (SectionLabel, SegmentedControl, AngularToggle, DoorwayCard, PrimaryButton) across all screens.
**Files:** Every screen `.kt` file (edits)
**Done when:** No screen has inline section-label or segmented-control code; all use shared components

### A.8 Font — downloadable Archivo
**What:** Add Archivo as a downloadable font (Google Fonts provider) — no APK bloat, works offline after first fetch. Add to `DisplayFontFamily`. Keep system sans-serif as fallback chain.
**Files:** `app/src/main/res/font/` (new XML), `AndroidManifest.xml` (edit), `Type.kt` (edit)
**Done when:** Archivo 900 renders for display text; JetBrains Mono for data; build succeeds

## Phase B — Chart Explorer

This is the full re-skin. The spec screens/charts.html is the contract. Rebuild ChartExplorerScreen from existing business logic + new spec-faithful UI.

### B.1 Cursor readout panel
**What:** Rebuild to match `.ce-readout`: gradient background, cursor timestamp in Amber2, per-PID values in 2-col grid with series-color dots and tabular values.
**Files:** `feature/charts/.../ChartExplorerScreen.kt`
**Done when:** Readout panel renders timestamp + 4 PID values matching spec layout

### B.2 Angular toggle channel chips
**What:** Replace Material FilterChip with `AngularToggle` component from Phase A. Each chip shows series-color swatch + PID abbreviation.
**Files:** `feature/charts/.../ChartExplorerScreen.kt`
**Done when:** Channel toggles render with angular corners + swatches + "RPM" / "THR" / "CLT" / "MAF" labels

### B.3 Stacked chart panel
**What:** Rebuild chart container to match spec's `.plotstack`:
- Per-chart header with series-color bar + PID name + cursor value
- Threshold bands shaded behind trace (coolant: alarm >108, warn >104, ok below)
- Shared cursor line across all charts (amber, dashed)
- WOT event marker (dashed amber vertical at the WOT entry timestamp)
- Y-axis min/max labels
- Area fill under trace (subtle, 7% opacity)
- X-axis time labels (0s, 10s, 20s, 30s)

**Files:** `feature/charts/.../ChartExplorerScreen.kt`, possibly new chart composables
**Done when:** Stacked charts render with all of: threshold bands, cursor line, WOT marker, y-axis labels, area fill, x-axis labels

### B.4 Bottom toolbar
**What:** Replace FilterChip toolbar with `AngularToggle` chips — Cursor / Zoom / Overlay / Grid. Center-aligned, floating at bottom of chart area.
**Files:** `feature/charts/.../ChartExplorerScreen.kt`
**Done when:** Toolbar renders 4 angular toggle chips centered at bottom

### B.5 Health note panel
**What:** Spec's "MAF dropout under sustained WOT" panel — warn dot + description + chevron.
**Files:** `feature/charts/.../ChartExplorerScreen.kt`
**Done when:** Health note renders with amber-border panel + warn dot + text

## Phase C — Screen-by-screen polish

Priority order: Garage → Sessions → Recording → Session Detail → DTC → Channel Set → Trends → Settings/Rules

### C.1 Garage
**Files:** `feature/garage/.../GarageScreen.kt`
- App bar: "EasyOBD" eyebrow + "GARAGE" 40sp title + "+" icon button
- Hero card: image placeholder with telltale adapter status + engine pill, 3-col health snapshot, gradient Connect & Record button + chevron
- Garage rows: compact cards with image placeholder, engine pill, health dot, session count
- Add Vehicle: notched ghost button

### C.2 Sessions
**Files:** `feature/sessions/.../SessionsScreen.kt`
- App bar: "14 logged" eyebrow + "SESSIONS" 40sp title + search icon
- Filter chips: vehicle dropdown, DTC dot filter, This month, WOT only
- Session cards: notched panels with cut accent, vehicle badge, name, sparkline (ChartRpm colored), meta row, status pills
- Recording banner: 8px left hazard stripe, timer, sample count
- FAB: notched amber rectangle with pulsing dot + "RECORD"

### C.3 Recording Live
**Files:** `feature/recording/.../RecordingScreen.kt`
- Hazard banner: 8px left stripe, amber-tinted bg, pulse animation on "Recording"
- Timer: HH:MM:SS in mono 46sp
- Live tiles: series-color dots (not squares), value colored by PID
- Live trace: RPM label + "last 30s" + sparkline with end dot
- Stop & Save: notched red rectangle with white square icon

### C.4 Session Detail
**Files:** `feature/sessiondetail/.../SessionDetailScreen.kt`
- Stats grid: 4-col, MetricReadout at 19sp
- Verdict strip: warn dot + summary text + subsystem pills (Coolant, Fuel trim, MAF, DTC)
- Doorway cards: use DoorwayCard component, sparkline for Charts, warning icon for DTC, compare icon for Overlay, download icon for Export

### C.5 DTC
**Files:** `feature/dtc/.../DtcScreen.kt`
- Freeze-frame grid: rule-colored left-edge bars on cells (alarm red 2px inset, warn amber 2px inset)
- Expanded DTC: notched panel with amber border
- Clear Codes: red-tinted ghost button

### C.6 Channel Set
**Files:** `feature/channels/.../ChannelSetScreen.kt`
- Minor: already 80% there. Polish rate meter percentage, Start button notch

### C.7 Trends
**Files:** `feature/trends/.../TrendsScreen.kt`
- Tile layout: series dot + tabular value + unit + sparkline + delta (▲/▼ colored)
- Attention list: notched panels with dot + text + chevron

### C.8 Settings + Rules
**Files:** `feature/settings/.../SettingsScreen.kt`, `RulesScreen.kt`
- Settings: icons in row leading spots, grouped list styling
- Rules: band bar labels at transition points

## Acceptance criteria
- [ ] All screens visually match design spec (verified via uiautomator dump + screencap comparison)
- [ ] App builds with zero errors (`assembleDebug`)
- [ ] All 63 existing tests pass
- [ ] Loading/error/empty states preserved
- [ ] All numeric readouts use JetBrains Mono tabular figures
- [ ] Archivo 900 renders for display text (if Phase A.8 executed)

## Not in scope
- Onboarding/welcome flow
- Chart cursor live-scrubbing polish (mode-gating)
- Chart per-PID Vico line colors (known Vico API limitation — CLAUDE.md)
- ECU Clear Codes wiring
- Adapter auto-connect implementation
- New functional features

## References
- CLAUDE.md — operational notes, build command, known dead-ends
- Design spec: `C:\Users\Kasim Alam\Downloads\EasyOBD-DesignGuide\EasyOBD Redesign.html`
- Screen specs: `C:\Users\Kasim Alam\Downloads\EasyOBD-DesignGuide\screens/`
- CSS tokens: `C:\Users\Kasim Alam\Downloads\EasyOBD-DesignGuide\screens\styles.css`
- Current TASKS.md (T-038–T-052 — will be revised)

## Open questions
- Archivo font: downloadable via Google Fonts provider? → Will attempt in Phase A.8. If rendering issues on emulator, fall back to system sans-serif 800.
- Vico threshold band fills: Vico 3.2.1 supports `CartesianChartModelProducer` but filled background regions may need custom `Decoration`. Spike if needed.
