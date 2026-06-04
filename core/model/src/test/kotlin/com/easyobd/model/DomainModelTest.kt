@file:Suppress("RemoveRedundantQualifierName")

package com.easyobd.model

import kotlinx.datetime.Instant
import kotlinx.serialization.json.Json
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DomainModelTest {

    private val json = Json { ignoreUnknownKeys = true }

    // ── Pid hex codes ────────────────────────────────────────────────

    @Test
    fun `PID hex codes match J1979 standard`() {
        assertEquals(0x0C, Pid.RPM.hex)
        assertEquals(0x04, Pid.CALCULATED_LOAD.hex)
        assertEquals(0x10, Pid.MAF.hex)
        assertEquals(0x0E, Pid.TIMING_ADVANCE.hex)
        assertEquals(0x11, Pid.THROTTLE_POSITION.hex)
        assertEquals(0x05, Pid.COOLANT_TEMP.hex)
        assertEquals(0x0F, Pid.INTAKE_AIR_TEMP.hex)
        assertEquals(0x0B, Pid.INTAKE_MAP.hex)
        assertEquals(0x06, Pid.STFT_BANK1.hex)
        assertEquals(0x07, Pid.LTFT_BANK1.hex)
        assertEquals(0x08, Pid.STFT_BANK2.hex)
        assertEquals(0x09, Pid.LTFT_BANK2.hex)
        assertEquals(0x0D, Pid.VEHICLE_SPEED.hex)
        assertEquals(0x1C, Pid.OBD_STANDARD.hex)
    }

    // ── ConnectionState sealed class ─────────────────────────────────

    @Test
    fun `ConnectionState has all four states`() {
        assertIs<ConnectionState.Disconnected>(ConnectionState.Disconnected)
        assertIs<ConnectionState.Connecting>(ConnectionState.Connecting)
        assertIs<ConnectionState.Connected>(ConnectionState.Connected(ConnectionInfo("VIN123", "ISO 9141-2", setOf())))
        assertIs<ConnectionState.Error>(ConnectionState.Error("timeout"))
    }

    // ── OperatingState enum ─────────────────────────────────────────

    @Test
    fun `OperatingState has all classification values`() {
        val states = OperatingState.entries.map { it.name }
        assertTrue("IDLE" in states)
        assertTrue("CRUISE" in states)
        assertTrue("WOT" in states)
        assertTrue("COLD" in states)
        assertTrue("WARM" in states)
        assertEquals(5, OperatingState.entries.size)
    }

    // ── Vehicle JSON round-trip ─────────────────────────────────────

    @Test
    fun `Vehicle serializes and deserializes`() {
        val vehicle = Vehicle(
            id = 1,
            name = "E46 330ci",
            make = "BMW",
            model = "330ci",
            year = 2005,
            engineCode = "M54B30",
            profileId = "m54b30",
            photoUri = "file://photo.jpg",
            createdAt = Instant.fromEpochMilliseconds(1700000000000L)
        )

        val encoded = json.encodeToString(Vehicle.serializer(), vehicle)
        val decoded = json.decodeFromString(Vehicle.serializer(), encoded)

        assertEquals(vehicle.id, decoded.id)
        assertEquals(vehicle.name, decoded.name)
        assertEquals(vehicle.engineCode, decoded.engineCode)
        assertEquals(vehicle.profileId, decoded.profileId)
        assertEquals(vehicle.createdAt, decoded.createdAt)
    }

    // ── Session model ───────────────────────────────────────────────

    @Test
    fun `Session holds channel set and timestamps`() {
        val session = Session(
            id = 1,
            vehicleId = 1,
            startedAt = Instant.fromEpochMilliseconds(1700000000000L),
            label = "WOT pull",
            sampleCount = 1500,
            channelSet = listOf(Pid.RPM, Pid.MAF, Pid.THROTTLE_POSITION)
        )
        assertEquals(1, session.vehicleId)
        assertEquals("WOT pull", session.label)
        assertEquals(1500, session.sampleCount)
        assertEquals(3, session.channelSet.size)
        assertEquals(Pid.RPM, session.channelSet[0])
    }

    // ── Reading model ───────────────────────────────────────────────

    @Test
    fun `Reading holds timestamped PID value`() {
        val reading = Reading(
            id = 1,
            sessionId = 1,
            tsMillis = 1700000000500L,
            pid = Pid.RPM,
            value = 3450.0,
            rawHex = "1A2B"
        )
        assertEquals(Pid.RPM, reading.pid)
        assertEquals(3450.0, reading.value)
        assertEquals("1A2B", reading.rawHex)
    }

    // ── Dtc model ───────────────────────────────────────────────────

    @Test
    fun `DtcStatus has all three status values`() {
        val statuses = DtcStatus.entries.map { it.name }
        assertTrue("STORED" in statuses)
        assertTrue("PENDING" in statuses)
        assertTrue("PERMANENT" in statuses)
    }

    @Test
    fun `Dtc holds code and status`() {
        val dtc = Dtc(
            id = 1,
            sessionId = 1,
            code = "P0301",
            description = "Cylinder 1 Misfire",
            status = DtcStatus.STORED
        )
        assertEquals("P0301", dtc.code)
        assertEquals(DtcStatus.STORED, dtc.status)
    }

    // ── ThresholdRule model ─────────────────────────────────────────

    @Test
    fun `ThresholdRule has green-low-high and explanation fields`() {
        val rule = ThresholdRule(
            id = 1,
            vehicleId = 1,
            pid = Pid.COOLANT_TEMP,
            operatingState = OperatingState.CRUISE,
            greenLow = 85.0, greenHigh = 105.0,
            yellowLow = 75.0, yellowHigh = 110.0,
            redLow = 65.0, redHigh = 115.0,
            explanationHigh = "Coolant temperature exceeds normal cruise range",
            explanationLow = "Coolant temperature is below normal cruise range",
            enabled = true
        )
        assertEquals(Pid.COOLANT_TEMP, rule.pid)
        assertEquals(OperatingState.CRUISE, rule.operatingState)
        assertEquals(85.0, rule.greenLow)
        assertTrue(rule.enabled)
    }

    // ── AdapterConfig and Transport ─────────────────────────────────

    @Test
    fun `AdapterConfig holds transport and address`() {
        val config = AdapterConfig(
            address = "00:11:22:33:44:55",
            transport = Transport.BLUETOOTH_SPP
        )
        assertEquals("00:11:22:33:44:55", config.address)
        assertEquals(Transport.BLUETOOTH_SPP, config.transport)
    }

    @Test
    fun `Transport enum has all three types`() {
        val transports = Transport.entries.map { it.name }
        assertTrue("BLUETOOTH_SPP" in transports)
        assertTrue("BLUETOOTH_BLE" in transports)
        assertTrue("WIFI" in transports)
    }

    // ── VehicleProfile ──────────────────────────────────────────────

    @Test
    fun `VehicleProfile holds fueling strategy and supported PIDs`() {
        val profile = VehicleProfile(
            id = "m54b30",
            name = "M54B30 (E46)",
            fuelingStrategy = FuelingStrategy.MAF,
            supportedPids = setOf(Pid.RPM, Pid.COOLANT_TEMP, Pid.MAF),
            displayConfig = "{}"
        )
        assertEquals("m54b30", profile.id)
        assertEquals(FuelingStrategy.MAF, profile.fuelingStrategy)
        assertEquals(3, profile.supportedPids.size)
    }

    // ── FreezeFrame ─────────────────────────────────────────────────

    @Test
    fun `FreezeFrame links pid value to DTC`() {
        val ff = FreezeFrame(
            id = 1,
            sessionId = 1,
            dtcCode = "P0301",
            pid = Pid.RPM,
            value = 5200.0
        )
        assertEquals("P0301", ff.dtcCode)
        assertEquals(Pid.RPM, ff.pid)
        assertEquals(5200.0, ff.value)
    }

    // ── RuleEvaluation ──────────────────────────────────────────────

    @Test
    fun `RuleEvaluation reports status per reading`() {
        val eval = RuleEvaluation(
            ruleId = 1,
            pid = Pid.COOLANT_TEMP,
            status = RuleStatus.CAUTION,
            readingValue = 112.0,
            explanation = "Coolant temp approaching high threshold"
        )
        assertEquals(RuleStatus.CAUTION, eval.status)
        assertEquals(112.0, eval.readingValue)
    }
}
