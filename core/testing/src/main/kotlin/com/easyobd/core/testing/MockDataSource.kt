package com.easyobd.core.testing

import com.easyobd.core.obd.VehicleDataSource
import com.easyobd.model.AdapterConfig
import com.easyobd.model.ConnectionInfo
import com.easyobd.model.ConnectionState
import com.easyobd.model.Dtc
import com.easyobd.model.FreezeFrame
import com.easyobd.model.Pid
import com.easyobd.model.Reading
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random
import kotlin.time.Duration

/**
 * Synthetic data source for off-car development and testing.
 *
 * Emits realistic curves for RPM, coolant temp, vehicle speed, and
 * throttle position. Supports injectable fault scenarios to verify
 * the rules engine without a real car.
 */
class MockDataSource : VehicleDataSource {

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val faultInjections = mutableMapOf<Pid, Double>()
    private var running = false
    private var tick = 0L

    override suspend fun connect(config: AdapterConfig): Result<ConnectionInfo> {
        _connectionState.value = ConnectionState.Connecting
        delay(50) // simulate handshake
        val info = ConnectionInfo(
            vin = "MOCK${config.address.takeLast(4)}VMOCK",
            protocol = "ISO 15765-4 (CAN) [MOCK]",
            supportedPids = Pid.entries.toSet()
        )
        _connectionState.value = ConnectionState.Connected(info)
        running = true
        return Result.success(info)
    }

    override suspend fun supportedPids(): Set<Pid> = Pid.entries.toSet()

    override fun readings(
        channels: Set<Pid>,
        intervalHint: Duration
    ): Flow<Reading> = flow {
        while (running) {
            for (pid in channels) {
                val faulted = faultInjections[pid]
                val value = if (faulted != null) {
                    faulted + Random.nextDouble(-0.5, 0.5)
                } else {
                    syntheticValue(pid, tick)
                }
                emit(
                    Reading(
                        id = 0,
                        sessionId = 0,
                        tsMillis = System.currentTimeMillis(),
                        pid = pid,
                        value = value,
                        rawHex = null
                    )
                )
            }
            tick++
            delay(intervalHint.inWholeMilliseconds)
        }
    }

    override suspend fun readDtcs(): List<Dtc> = emptyList()

    override suspend fun readFreezeFrame(): List<FreezeFrame> = emptyList()

    override fun disconnect() {
        running = false
        _connectionState.value = ConnectionState.Disconnected
    }

    /**
     * Inject a fault for a specific PID. All subsequent readings for
     * this PID will carry [abnormalValue] with small random jitter.
     */
    fun injectFault(pid: Pid, abnormalValue: Double) {
        faultInjections[pid] = abnormalValue
    }

    /** Remove an injected fault. */
    fun clearFault(pid: Pid) {
        faultInjections.remove(pid)
    }

    // ── Synthetic value generators ──────────────────────────────────

    private fun syntheticValue(pid: Pid, tick: Long): Double {
        val t = tick.toDouble()
        return when (pid) {
            Pid.RPM -> rpmCurve(t)
            Pid.COOLANT_TEMP -> 92.0 + 3.0 * sin(t * 0.02) + Random.nextDouble(-0.5, 0.5)
            Pid.VEHICLE_SPEED -> speedCurve(t)
            Pid.THROTTLE_POSITION -> throttleCurve(t)
            Pid.CALCULATED_LOAD -> 35.0 + 25.0 * sin(t * 0.015) + Random.nextDouble(-2.0, 2.0)
            Pid.MAF -> 15.0 + 10.0 * sin(t * 0.02) + Random.nextDouble(-0.5, 0.5)
            Pid.TIMING_ADVANCE -> 15.0 + 10.0 * sin(t * 0.01) + Random.nextDouble(-1.0, 1.0)
            Pid.INTAKE_AIR_TEMP -> 35.0 + 5.0 * sin(t * 0.005) + Random.nextDouble(-1.0, 1.0)
            Pid.INTAKE_MAP -> 100.0 + Random.nextDouble(-5.0, 5.0)
            Pid.STFT_BANK1 -> sin(t * 0.03) * 5.0 + Random.nextDouble(-1.0, 1.0)
            Pid.LTFT_BANK1 -> sin(t * 0.01) * 3.0 + Random.nextDouble(-0.5, 0.5)
            Pid.STFT_BANK2 -> sin(t * 0.03 + 1.0) * 5.0 + Random.nextDouble(-1.0, 1.0)
            Pid.LTFT_BANK2 -> sin(t * 0.01 + 1.0) * 3.0 + Random.nextDouble(-0.5, 0.5)
            else -> Random.nextDouble(0.0, 50.0)
        }
    }

    /**
     * RPM sine-wave curve: idle → cruise → idle oscillation.
     * Simulates the engine cycling between idle (~800) and light cruise (~2800).
     */
    private fun rpmCurve(t: Double): Double {
        val base = 1800.0 + 1000.0 * sin(t * 0.05)
        return base.coerceIn(600.0, 7000.0) + Random.nextDouble(-30.0, 30.0)
    }

    private fun speedCurve(t: Double): Double {
        val base = 60.0 + 40.0 * sin(t * 0.025)
        return base.coerceAtLeast(0.0) + Random.nextDouble(-1.0, 1.0)
    }

    private fun throttleCurve(t: Double): Double {
        val base = 15.0 + 10.0 * sin(t * 0.03)
        return base.coerceIn(0.0, 100.0) + Random.nextDouble(-0.5, 0.5)
    }
}
