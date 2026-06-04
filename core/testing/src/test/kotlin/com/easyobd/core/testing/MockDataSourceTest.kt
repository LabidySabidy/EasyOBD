package com.easyobd.core.testing

import com.easyobd.model.AdapterConfig
import com.easyobd.model.ConnectionState
import com.easyobd.model.Pid
import com.easyobd.model.Transport
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class MockDataSourceTest {

    private val source = MockDataSource()

    @Test
    fun `initial state is Disconnected`() {
        assertEquals(ConnectionState.Disconnected, source.connectionState.value)
    }

    @Test
    fun `connect transitions to Connected and returns info`() = runTest {
        val config = AdapterConfig("00:11:22:33:44:55", Transport.BLUETOOTH_SPP)
        val result = source.connect(config)

        assertTrue(result.isSuccess)
        val info = result.getOrThrow()
        assertTrue(info.vin.startsWith("MOCK"))
        assertTrue(info.supportedPids.isNotEmpty())

        assertIs<ConnectionState.Connected>(source.connectionState.value)
    }

    @Test
    fun `supportedPids returns a non-empty set`() = runTest {
        source.connect(AdapterConfig("aa", Transport.BLUETOOTH_SPP))
        val pids = source.supportedPids()
        assertTrue(pids.isNotEmpty())
        assertTrue(Pid.RPM in pids)
    }

    @Test
    fun `readings emits synthetic data with expected PIDs`() = runTest {
        source.connect(AdapterConfig("aa", Transport.BLUETOOTH_SPP))

        val channels = setOf(Pid.RPM, Pid.COOLANT_TEMP, Pid.VEHICLE_SPEED)
        val readings = source.readings(channels, intervalHint = 50.milliseconds)
            .take(10)
            .toList()

        assertEquals(10, readings.size)

        // All readings should be from the requested channel set
        readings.forEach { reading ->
            assertTrue(reading.pid in channels)
            assertTrue(reading.tsMillis > 0)
            assertTrue(reading.value.isFinite())
        }

        // RPM should be non-zero (simulated idle/curve)
        val rpmReadings = readings.filter { it.pid == Pid.RPM }
        assertTrue(rpmReadings.isNotEmpty())
        assertTrue(rpmReadings.any { it.value in 600.0..7000.0 })
    }

    @Test
    fun `disconnect returns to Disconnected state`() = runTest {
        source.connect(AdapterConfig("aa", Transport.BLUETOOTH_SPP))
        assertTrue(source.connectionState.value is ConnectionState.Connected)

        source.disconnect()
        assertEquals(ConnectionState.Disconnected, source.connectionState.value)
    }

    @Test
    fun `injectFault modifies a PIDs output`() = runTest {
        source.connect(AdapterConfig("aa", Transport.BLUETOOTH_SPP))

        // Inject a lean condition on STFT
        source.injectFault(Pid.STFT_BANK1, abnormalValue = 25.0)

        val readings = source.readings(setOf(Pid.STFT_BANK1), intervalHint = 50.milliseconds)
            .take(5)
            .toList()

        // Should see the injected value in at least some readings
        assertTrue(readings.any { it.value >= 23.0 })
    }

    @Test
    fun `connection state flow reflects all transitions`() = runTest {
        val states = mutableListOf<ConnectionState>()

        // Collect initial state
        states.add(source.connectionState.value)

        source.connect(AdapterConfig("aa", Transport.BLUETOOTH_SPP))
        states.add(source.connectionState.value)

        source.disconnect()
        states.add(source.connectionState.value)

        assertIs<ConnectionState.Disconnected>(states[0])
        assertIs<ConnectionState.Connected>(states[1])
        assertIs<ConnectionState.Disconnected>(states[2])
    }
}
