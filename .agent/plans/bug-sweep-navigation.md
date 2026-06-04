# Fix Plan — Navigation + Interaction Bug Sweep

## Root cause
Composable callbacks (`onBack`, `onChartExplorer`, `onDtc`, `onStartRecording`, etc.) are declared in function signatures but the actual `onClick` handlers call placeholder lambdas (`{ /* back nav */ }`) instead of invoking the callback.

## Fix list

1. Channel Set back button → wire to `onBack`
2. Channel Set Ambient/Custom presets → call `viewModel.setPreset()`
3. Sessions filter chips overflow → limit to visible count + scroll
4. Sessions FAB shape → remove nested NotchedPanel, use proper amber FAB
5. Recording back button → wire to `onBack`
6. Recording Stop & Save → wire to `onStop`
7. Session Detail back button → wire to `onBack`
8. Session Detail Doorway cards → wire to `onChartExplorer`, `onDtc`, `onCompare`
9. Session Detail Export doorway → trigger actual CSV export
10. Session Detail verdict strip → make tappable
11. Trends range selector → call `range` setter
12. Settings empty sections → they're cosmetic, populated with mock rows
13. Chart Explorer non-interactive → verify Vico drag + cursor are wired

## Approach
Each fix: read the file → find the placeholder → wire the callback → build → repeat.
13 files touched, all mechanical fixes.
