## Design System Redesign (Instrument Cluster Skin)

### Phase A — Design System Foundation
- [x] T-038 — Translate CSS color tokens to Compose
  Done when: `Color.kt` contains all design-spec surface, accent, status, and chart-series colors ✅
- [x] T-039 — Update type system (system sans-serif 700 + JetBrains Mono)
  Done when: `Type.kt` has correct display/metric styles ✅
- [x] T-040 — Build NotchedPanel reusable component
  Done when: Clipped top-right corner + amber cut accent ✅
- [x] T-041 — Build StatusDot + StatusPill + TelltaleLabel
  Done when: Glowing dot, pill, uppercase mono with dot ✅
- [x] T-042 — Build MetricReadout
  Done when: Label + tabular value + unit ✅

### Phase A (new) — Shared component expansion
- [x] T-053 — Build SectionLabel component
  Done when: Uppercase mono + trailing divider line; build succeeds
- [x] T-054 — Build AngularToggle component
  Done when: Sharp-corner chip with swatch square + label; on/off states match `.tog`
- [x] T-055 — Build SegmentedControl component
  Done when: Equally-spaced segments with selected background
- [x] T-056 — Build PrimaryButton + GhostButton components
  Done when: Amber gradient button + ghost outline button
- [x] T-057 — Build DoorwayCard component
  Done when: Notched panel with telltale header + icon area + title/subtitle
- [x] T-058 — Consume shared components in screens
  Done when: SessionDetail uses DoorwayCard, all screens use SectionLabel where applicable
- [x] T-059 — Archivo downloadable font
  Done when: Archivo 900 renders for display text; build succeeds ✅

### Phase B — Chart Explorer
- [x] T-060 — Angular toggle channel chips ✅
- [x] T-061 — Threshold band fills ✅
- [x] T-062 — Shared cursor overlay + WOT marker ✅
- [x] T-063 — Y-axis labels + per-chart headers ✅
- [x] T-064 — Bottom toolbar with AngularToggle ✅

### Phase C — Screen polish
- [x] T-065 — Garage: app bar + PrimaryButton + GhostButton ✅
- [x] T-066 — Sessions: app bar + notched cards + FAB ✅
- [x] T-067 — Recording: series-color dots on live tiles ✅
- [x] T-068 — DTC: rule-colored left-edge bars on freeze-frame cells ✅
- [x] T-069 — Trends: SegmentedControl swap ✅
- [x] T-070 — Session Detail: DoorwayCard from shared components ✅
- [x] T-071 — Channel Set: PrimaryButton Start Recording ✅
- [x] T-072 — Settings: icon rows ✅
