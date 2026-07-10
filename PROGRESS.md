# Progress — EasyOBD


<!-- session-in-progress:start=2026-07-10T21:42:57.013Z -->
## 2026-07-10 17:33 — **Changed:** 10 files — `BleTransport.kt` (new), `TransportFactory.kt`, `Elm327D... _(in progress)_
**Changed:** 10 files — `BleTransport.kt` (new), `TransportFactory.kt`, `Elm327DataSource.kt`, `DataSourceModule.kt`, `CrashLogger.kt` (new), `AppLogger.kt` (new), `LoggingModule.kt` (new), `EasyOBDApplication.kt`, `RecordingManager.kt`, `SessionsViewModel.kt`, `SessionsScreen.kt`

**Verified:** `assembleDebug` = BUILD SUCCESSFUL, 63/63 tests pass (0 failures)

**Next:** Find the Veepeak MAC address, set it via adb, desk test the BLE connection.
<!-- end-session-in-progress -->
## 2026-07-10 18:00 — Real-car readiness: 4 blockers fixed
**Context:** Deep dive revealed 4 blockers preventing a real-adapter desk test. All fixed.

1. **Runtime Bluetooth permissions** — `SessionsScreen` gates Record button behind `RequestMultiplePermissions` (BLUETOOTH_SCAN + CONNECT on 12+, ACCESS_FINE_LOCATION on older)
2. **Foreground service wiring** — `RecordingManager` starts `RecordService` on recording begin, stops on end. Recording survives backgrounding.
3. **Crash + log persistence** — `CrashLogger` writes crashes to `files/crash-<timestamp>.txt`, lifecycle events to `files/easyobd.log` (500KB rolling). `AppLogger` interface bridges core → app.
4. **BLE transport** — `BleTransport` implements GATT + Nordic UART Service. Bridges GATT notifications to piped streams for `Elm327CommandEngine`. Wired through `TransportFactory`.

**Changed:** BleTransport.kt (new), CrashLogger.kt (new), AppLogger.kt (new), LoggingModule.kt (new), TransportFactory.kt, Elm327DataSource.kt, DataSourceModule.kt, EasyOBDApplication.kt, RecordingManager.kt, SessionsViewModel.kt, SessionsScreen.kt
**Verified:** assembleDebug = BUILD SUCCESSFUL, 63/63 tests pass, 0 failures
**Next:** Desk test with Veepeak OBDCheck BLE — pair adapter, set MAC via adb sqlite3, press Record, verify AT handshake in logcat

## 2026-06-05 04:46 — T-076 + T-073: Spec FK wiring and connection profiles
**Next:** T-074 (guided setup wizard) or T-075 (auto-record dependent PIDs)

## 2026-06-04 18:39 — PRD v2.0 integrated, Phase 1 80%
PRD v2.0 integrated into VISION, PLAN, TASKS, CLAUDE.md. 45 new tasks T-073–T-117 across 5 phases.

**Changed:** VISION.md, PLAN.md, TASKS.md, CLAUDE.md
**Next:** Phase 1 remaining: connection profiles (T-073), guided setup wizard (T-074)

## 2026-06-04 17:45 — Onboarding flow built
**Changed:** OnboardingScreen.kt, OnboardingViewModel.kt (new), MainActivity.kt
**Verified:** assembleDebug + test = BUILD SUCCESSFUL, 63 tests pass

## 2026-06-04 17:10 — Design system redesign complete
Phase A-C: 10 screens re-skinned with Instrument Cluster Skin, Archivo font, NotchedPanel, status components.
**Verified:** assembleDebug + test = BUILD SUCCESSFUL, 63/63 tests pass

## 2026-06-04 14:57 — Session overlay/compare + DTC freeze-frame real data
**Verified:** assembleDebug test 63/63 green
