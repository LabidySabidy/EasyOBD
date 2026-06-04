# Fix Plan — Session Overlay/Compare (T-053)

## Goal
Tap "Overlay run" doorway on Session Detail → pick another session → Chart Explorer renders both traces overlaid.

## Approach
ChartExplorerViewModel already has `loadCompareSession()` / `clearCompare()`. Need: (a) session picker dialog in SessionDetail, (b) navigation to carry compareSessionId, (c) ChartExplorer to load compare data.

## Files
- SessionDetailScreen.kt — add session picker dialog
- SessionDetailViewModel.kt — fetch other sessions for vehicle
- MainActivity.kt — extend Screen.ChartExplorer with compareSessionId
- ChartExplorerScreen.kt — call loadCompareSession on LaunchedEffect
