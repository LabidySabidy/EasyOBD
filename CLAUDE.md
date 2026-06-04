# EasyOBD — Project Brief for Claude

> Read this first. It tells you what EasyOBD is, how it's built, how to run it,
> and how to make changes without breaking things. The last agent wasted hours on
> build failures and non-working adb taps — learn from that.

---

## ⚠️ OPERATIONAL NOTES — READ BEFORE DOING ANYTHING

### Build command (THIS IS THE ONLY ONE THAT WORKS)

`./gradlew` DOES NOT WORK on this Windows machine (JDK 21 + Unix domain socket incompatibility). Use this EXACT command:

```bash
export JAVA_HOME="$HOME/.jdks/temurin-21/jdk-21.0.11+10"
$JAVA_HOME/bin/java -cp gradle/wrapper/gradle-wrapper.jar \
  org.gradle.wrapper.GradleWrapperMain assembleDebug test --no-daemon
```

If you get a build failure, rerun with `--no-daemon 2>&1 | grep "^e:" | head -15` to see errors. Never try `./gradlew`, never try `gradle`, never try JDK 17. This command is proven to work.

### adb path (with spaces)

The adb binary is at this EXACT path (user folder has a space):
```
/c/Users/Kasim\ Alam/AppData/Local/Android/Sdk/platform-tools/adb
```
Use it with the backslash-escaped space in bash. Do not use bare `adb`.

### adb taps DO NOT WORK on Compose buttons

The Android emulator (API 35) does not register `adb input tap` on Compose `Button`, `FloatingActionButton`, or `NavigationBarItem`. This is a known Compose touch pipeline quirk. You will waste hours trying different coordinates, swipe events, and `sendevent`. They will not work.

**What DOES work for verification:**
- `uiautomator dump` + grep for text content (proves UI rendered)
- `adb shell screencap` + pull the PNG
- `adb shell run-as com.easyobd sqlite3 databases/easyobd.db` queries (proves data persisted)
- Build + test output (proves code is correct)

**If you absolutely need to test interaction via adb**, add a temporary Android `android.widget.Button` or use `adb shell am broadcast` with a custom intent. Compose buttons will never respond to adb taps on this emulator.

### Git state

Everything is untracked. Only 2 commits exist (initial scaffold). The entire app lives in the working directory. If you make changes, verify with `git status`. Commit your work.

### Known dead-ends (DO NOT investigate these)

- **DoorwayCard onClick** — it IS wired: `Column(Modifier.clickable(onClick = onClick))` in `SessionDetailScreen.kt`. The other agent misread. Do not spend time on this.
- **Chart per-PID colors** — Vico 3.2.1 defaults all lines to blue. `LineCartesianLayer.Line` constructor uses `LineFill` not `Fill`. This is a known Vico API issue — files a ticket, don't fix it yet.
- **Settings "incomplete"** — the adapter hero, grouped list rows, toggles, and Rule Editor (separate screen) are all built. It has everything shown in the design spec.
- **Gradle daemon** — it works. Don't try to fix it.

---

## What EasyOBD Is

A native Android app that connects to an OBD-II adapter, records diagnostic sessions from cars, and turns the data into pro-grade interactive visualizations with rule-based health insight. **Record-then-review**, not a live dashboard. Read-only diagnostics, not a tuning tool. Local-first, single-device.

Built for Kasim — a senior engineer with a data-viz background who maintains several BMWs. Consumer-grade polish wrapping pro-grade analytical depth.

---

## Architecture at a Glance

```
Multi-module Android (18 modules built, 7 planned) — "Now in Android" style

BUILT:
:app              → Compose host, Hilt DI, NavigationBar, Screen-based overlay nav
:core:model        → Pure Kotlin domain models (Reading, Session, Pid, Vehicle…)
:core:designsystem → Theme + reusable components (NotchedPanel, StatusDot, AngularToggle…)
:core:database     → Room entities + DAOs (ReadingDao, SessionDao, DtcDao, ThresholdRuleDao…)
:core:obd          → ELM327 AT protocol engine + Bluetooth/WiFi transports
:core:data         → Repositories + RecordingManager + Hilt DI modules
:core:rules        → RuleEvaluator + OperatingStateClassifier + OutlierDetector
:core:testing      → MockDataSource for off-car development
:feature:onboarding → 3-step welcome flow (Welcome → Add Vehicle → Pair Adapter)
:feature:garage    → Vehicle list, hero card, Connect & Record, health snapshot
:feature:sessions  → Session library (sparklines, notched cards, recency) + Record FAB
:feature:sessiondetail → Doorway cards (Charts, DTC, Compare, Export) + stats grid
:feature:charts    → Chart Explorer (Vico time-series, threshold bands, cursor overlay, WOT markers)
:feature:trends    → Per-vehicle health trends (tile grid, segmented range, attention list)
:feature:settings  → Settings + Rules screens
:feature:recording → Live recording (hazard banner, timer, tile grid, Stop & Save)
:feature:channels  → Channel Set (PID toggles, rate meter, presets)
:feature:dtc       → DTC + Freeze Frame (expandable, rule-colored cells, legend)

PLANNED (PRD v2.0):
:core:forecast     → Issue Forecast engine (regression + CUSUM)
:core:can          → ECUMaster CAN data source (Phase 5, separate branch)
:feature:vehicledetail → Rich per-vehicle surface
:feature:liveview  → Tiles/Gauges/Graph live monitoring
:feature:maintenance → Service history, reminders, attachments
:feature:specs     → Versioned alignment/suspension spec store
:feature:buildlog  → Build entries, parts list, gallery, PDF+QR export
```

**Data flow:** OBD adapter → `Elm327DataSource` → `VehicleDataSource` → Repo → ViewModel (`StateFlow`) → Compose UI. Room persistence throughout. Hilt DI everywhere.

**New deps (when phases begin):** OSMDroid (maps), ZXing (QR), Room FTS5 (search)

---

## Toolchain (exact versions — don't change)

| Component | Version | Notes |
|---|---|---|
| Kotlin | 2.3.21 | |
| AGP | 8.10.0 | |
| Gradle | 8.11.1 | |
| KSP | 2.3.9 | |
| Hilt | 2.58 | **Do not upgrade** — 2.59+ requires AGP 9.0 |
| Room | 2.8.4 | |
| Compose BOM | 2025.12.00 | |
| Vico (charts) | 3.2.1 | `com.patrykandpatrick.vico:compose` (NOT `compose-m3`) |
| JDK | 21.0.11 (Temurin) | `~/.jdks/temurin-21/jdk-21.0.11+10` |
| minSdk | 26 | targetSdk 36 |

---

## How to Verify Your Work

After any code change, run this sequence:
```bash
# 1. Build + test
$JAVA_HOME/bin/java -cp gradle/wrapper/gradle-wrapper.jar \
  org.gradle.wrapper.GradleWrapperMain assembleDebug test --no-daemon

# 2. Deploy
/c/Users/Kasim\ Alam/AppData/Local/Android/Sdk/platform-tools/adb install -r \
  app/build/outputs/apk/debug/app-debug.apk

# 3. Launch
/c/Users/Kasim\ Alam/AppData/Local/Android/Sdk/platform-tools/adb shell am force-stop com.easyobd
/c/Users/Kasim\ Alam/AppData/Local/Android/Sdk/platform-tools/adb shell am start -n com.easyobd/.MainActivity

# 4. Verify UI rendered (check for expected text)
sleep 3
/c/Users/Kasim\ Alam/AppData/Local/Android/Sdk/platform-tools/adb shell \
  'uiautomator dump /data/local/tmp/ui.xml && cat /data/local/tmp/ui.xml' | grep -oP 'text="[^"]*"' | sort -u

# 5. Check for crashes
/c/Users/Kasim\ Alam/AppData/Local/Android/Sdk/platform-tools/adb shell pidof com.easyobd
```

---

## Navigation Architecture

`MainActivity.kt` uses a sealed class `Screen` for navigation:
```kotlin
sealed class Screen {
    data object Tabs : Screen()
    data class SessionDetail(val sessionId: Long) : Screen()
    data class ChartExplorer(val sessionId: Long) : Screen()
    data class Dtc(val sessionId: Long) : Screen()
    data object ChannelSet : Screen()
    data object Recording : Screen()
    data object Rules : Screen()
}
```

Full-screen overlays hide the bottom nav bar. Back buttons call `currentScreen = Screen.Tabs`.
Adding a new screen means: add to sealed class → add `when` branch → wire callbacks.

---

## How the UI is Built

### Theme tokens (`:core:designsystem/theme/Color.kt`)
- Graphite machined-panel surfaces: `Surface0` → `Surface4` (#0B0E12 → #26303C)
- Signal amber accent: `Amber` (#F6A31F), `Amber2`, `AmberDim`, `AmberLine`
- Status vocabulary: `StatusOk` (#2FD396), `StatusWarn` (#F6A31F), `StatusAlarm` (#FF4D54)
- Chart series: `ChartRpm`, `ChartThr`, `ChartClt`, `ChartMaf`, `ChartSpd` (distinct from status)
- Text: `Text1` (#E9EEF3), `Text2` (#9AA7B4), `Text3` (#64717E)

### Reusable components (`:core:designsystem/component/`)
- `NotchedPanel` — clipped top-right corner + amber cut accent. Use as `NotchedPanel { content }`
- `NotchedPanelLarge` — 22dp notch variant
- `StatusDot(status)` — glowing telltale: `OK`/`WARN`/`ALARM`/`OFF`
- `StatusPill(text, status)` — mono label + dot pill
- `TelltaleLabel(text, status, color)` — uppercase mono label + dot
- `MetricReadout(label, value, unit)` — tabular value in JetBrains Mono with unit
- `NotchShape` — the shape class used by NotchedPanel

### Screen pattern
Every screen: composable → hiltViewModel() → collectAsStateWithLifecycle() → when(isLoading/error/empty) → content.

---

## Current State (June 4, 2026)

| Screen | Status | Notes |
|---|---|---|
| Garage | ✅ | Hero card, rows, long-press delete, app bar, PrimaryButton |
| Channel Set | ✅ | PID toggles, rate meter, presets, PrimaryButton |
| Recording Live | ✅ | Hazard banner, timer, series-color dots, Stop & Save |
| Sessions | ✅ | Notched cards, sparklines, badges, pills, recency, notched FAB |
| Session Detail | ✅ | Doorway cards (shared DoorwayCard), stats grid, compare picker |
| Chart Explorer | ✅ | Threshold bands, cursor overlay, WOT markers, angular toggles, y-axis labels |
| DTC | ✅ | Expandable list, rule-colored left-edge bars, freeze-frame grid |
| Trends | ✅ | SegmentedControl, tile grid, attention list |
| Settings | ✅ | Adapter hero, grouped list with icons → Rules navigates |
| Rules | ✅ | Band bars, gate chips, toggles, Add Rule, explanation text |
| Onboarding | ✅ | 3-step flow (Welcome → Add Vehicle → Pair Adapter) |

**Design system:** Archivo downloadable font, NotchedPanel with amber cut accent, StatusDot/Pill/TelltaleLabel, MetricReadout, SectionLabel, AngularToggle, SegmentedControl, PrimaryButton/GhostButton, DoorwayCard.

**DB:** 6 sessions, vehicle "E46 330i". Session #1 has 44 readings (RPM/COOLANT_TEMP/VEHICLE_SPEED/THROTTLE_POSITION).

**Tests:** 63 unit tests across model, database, testing, obd, rules modules.

**Next (PRD v2.0 Phase 1 remaining):**
1. Per-vehicle connection profiles (G2)
2. Guided setup wizard (G4)
3. Auto-record dependent PIDs (G3)
4. Spec FK wiring in Session (E5 passive)

**Phase 2 (The Moat):** GPS map panel (OSMDroid), in-log bookmarks, RPM×load heatmap, scatter chart
**Phase 3 (Ownership):** Service history, reminders, spec store, live monitoring
**Phase 4 (Build Docs + Forecast):** Build log, Issue Forecast engine, session comparison

---

## File Map (key files)

```
app/.../MainActivity.kt              ← Nav shell, Screen state machine
app/.../service/RecordService.kt     ← Foreground recording service

core/designsystem/theme/Color.kt     ← All color tokens
core/designsystem/theme/Type.kt      ← Typography (system 700 + JetBrains Mono)
core/designsystem/theme/Theme.kt     ← EasyOBDTheme + dark scheme
core/designsystem/component/NotchedPanel.kt    ← NotchShape + NotchedPanel
core/designsystem/component/StatusComponents.kt ← StatusDot/Pill/TelltaleLabel/MetricReadout

core/database/dao/ReadingDao.kt      ← getBySessionId, getBySessionAndPid, getStatsBySession
core/database/dao/SessionDao.kt      ← getAll, getByVehicleId
core/database/dao/ThresholdRuleDao.kt

core/data/repository/RecordingManager.kt  ← connect, startRecording, stopRecording, State(sessionId)
core/data/repository/SessionRepository.kt
core/data/repository/DtcRepository.kt

feature/garage/GarageScreen.kt       ← Hero card, rows, Add Vehicle dialog
feature/sessions/SessionsScreen.kt   ← Cards + sparklines + FAB
feature/sessions/SessionsViewModel.kt ← Sparkline data loading + decimate()

feature/sessiondetail/SessionDetailScreen.kt  ← Doorway cards, stats grid, verdict strip
feature/sessiondetail/SessionDetailViewModel.kt ← Uri-based CSV export

feature/charts/ChartExplorerScreen.kt    ← Cursor panel, stacked Vico, toolbar
feature/charts/ChartExplorerViewModel.kt ← Load session readings

feature/trends/TrendsScreen.kt       ← Range selector, tile grid
feature/trends/TrendsViewModel.kt    ← Time-range filtered trends

feature/settings/SettingsScreen.kt   ← Adapter hero, grouped list
feature/settings/RulesScreen.kt      ← Band bars, gate chips, toggles (separate screen)

feature/recording/RecordingScreen.kt ← Hazard banner, live tiles, Stop & Save
feature/channels/ChannelSetScreen.kt ← PID list, rate meter, presets
feature/dtc/DtcScreen.kt             ← Dynamic DTC list, freeze frame grid
