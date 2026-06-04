package com.easyobd.core.obd

import com.easyobd.model.Pid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class Elm327CommandEngineTest {

    private lateinit var transport: MockElmTransport
    private lateinit var engine: Elm327CommandEngine

    @Before
    fun setup() {
        transport = MockElmTransport()
        engine = Elm327CommandEngine(transport, commandTimeoutMs = 500)
    }

    @After
    fun teardown() {
        engine.close()
        transport.disconnect()
    }

    // ── Basic command/response ──

    @Test
    fun `execute ATZ returns response lines`() {
        runBlocking {
            transport.connect()
            engine.open()
            val result = async(Dispatchers.IO) { engine.execute("ATZ") }
            val sent = transport.readSentCommand()
            assertEquals("ATZ", sent)
            transport.writeResponse("ELM327 v1.5")
            val lines = result.await()
            assertEquals(listOf("ELM327 v1.5"), lines)
        }
    }

    @Test
    fun `execute strips echo from response`() {
        runBlocking {
            transport.connect()
            engine.open()
            val result = async(Dispatchers.IO) { engine.execute("ATE0") }
            assertEquals("ATE0", transport.readSentCommand())
            transport.writeResponse("OK")
            val lines = result.await()
            assertEquals(listOf("OK"), lines)
        }
    }

    @Test
    fun `execute strips blank lines and prompt`() {
        runBlocking {
            transport.connect()
            engine.open()
            val result = async(Dispatchers.IO) { engine.execute("ATL0") }
            assertEquals("ATL0", transport.readSentCommand())
            transport.writeResponse("OK")
            val lines = result.await()
            assertEquals(listOf("OK"), lines)
        }
    }

    @Test(expected = Elm327Exception::class)
    fun `throws on NO DATA response`() {
        runBlocking {
            transport.connect()
            engine.open()
            val result = async(Dispatchers.IO) { engine.execute("0100") }
            transport.readSentCommand()
            transport.writeResponse("NO DATA")
            result.await()
        }
    }

    @Test(expected = Elm327Exception::class)
    fun `throws on UNABLE TO CONNECT`() {
        runBlocking {
            transport.connect()
            engine.open()
            val result = async(Dispatchers.IO) { engine.execute("0100") }
            transport.readSentCommand()
            transport.writeResponse("UNABLE TO CONNECT")
            result.await()
        }
    }

    @Test
    fun `throws on command timeout`() {
        runBlocking {
            transport.connect()
            engine.open()
            try {
                withTimeout(3000) {
                    engine.execute("ATZ")
                }
                assertTrue("Expected timeout exception", false)
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                // Expected
            }
        }
    }

    // ── Mode 01 request builder ──

    @Test
    fun `mode01Request builds correct hex string`() {
        assertEquals("010C", Elm327CommandEngine.mode01Request(Pid.RPM))
        assertEquals("0105", Elm327CommandEngine.mode01Request(Pid.COOLANT_TEMP))
        assertEquals("010D", Elm327CommandEngine.mode01Request(Pid.VEHICLE_SPEED))
        assertEquals("0111", Elm327CommandEngine.mode01Request(Pid.THROTTLE_POSITION))
        assertEquals("0110", Elm327CommandEngine.mode01Request(Pid.MAF))
    }

    // ── Mode 01 response parsing ──

    @Test
    fun `parseMode01Response RPM`() {
        val value = Elm327CommandEngine.parseMode01Response(
            Pid.RPM, listOf("41 0C 1A F8")
        )
        assertEquals(1726.0, value!!, 0.001)
    }

    @Test
    fun `parseMode01Response coolant temp`() {
        val value = Elm327CommandEngine.parseMode01Response(
            Pid.COOLANT_TEMP, listOf("41 05 5C")
        )
        assertEquals(52.0, value!!, 0.001)
    }

    @Test
    fun `parseMode01Response vehicle speed`() {
        val value = Elm327CommandEngine.parseMode01Response(
            Pid.VEHICLE_SPEED, listOf("41 0D 55")
        )
        assertEquals(85.0, value!!, 0.001)
    }

    @Test
    fun `parseMode01Response throttle position`() {
        val value = Elm327CommandEngine.parseMode01Response(
            Pid.THROTTLE_POSITION, listOf("41 11 4C")
        )
        assertEquals(29.8, value!!, 0.1)
    }

    @Test
    fun `parseMode01Response MAF`() {
        val value = Elm327CommandEngine.parseMode01Response(
            Pid.MAF, listOf("41 10 01 A0")
        )
        assertEquals(4.16, value!!, 0.01)
    }

    @Test
    fun `parseMode01Response timing advance`() {
        val value = Elm327CommandEngine.parseMode01Response(
            Pid.TIMING_ADVANCE, listOf("41 0E 64")
        )
        assertEquals(-14.0, value!!, 0.001)
    }

    @Test
    fun `parseMode01Response fuel trim`() {
        val value = Elm327CommandEngine.parseMode01Response(
            Pid.STFT_BANK1, listOf("41 06 80")
        )
        assertEquals(0.0, value!!, 0.001)

        val rich = Elm327CommandEngine.parseMode01Response(
            Pid.STFT_BANK1, listOf("41 06 90")
        )
        assertEquals(12.5, rich!!, 0.01)
    }

    @Test
    fun `parseMode01Response with multiline response`() {
        val value = Elm327CommandEngine.parseMode01Response(
            Pid.RPM, listOf("41 00 BE 3F A8 13", "41 0C 0B B8")
        )
        assertEquals(750.0, value!!, 0.01)
    }

    @Test
    fun `parseMode01Response returns null on missing data`() {
        val value = Elm327CommandEngine.parseMode01Response(
            Pid.RPM, listOf("41 00 BE 3F A8 13")
        )
        assertNull(value)
    }

    @Test
    fun `parseMode01Response returns null on empty response`() {
        val value = Elm327CommandEngine.parseMode01Response(Pid.RPM, emptyList())
        assertNull(value)
    }

    // ── Serialization (Mutex) ──

    @Test
    fun `commands are serialized via mutex`() {
        runBlocking {
            transport.connect()
            engine.open()
            val cmd1 = async(Dispatchers.IO) { engine.execute("ATZ") }
            val cmd2 = async(Dispatchers.IO) { engine.execute("ATE0") }
            assertEquals("ATZ", transport.readSentCommand())
            transport.writeResponse("ELM327 v1.5")
            val r1 = cmd1.await()
            assertEquals(listOf("ELM327 v1.5"), r1)
            assertEquals("ATE0", transport.readSentCommand())
            transport.writeResponse("OK")
            val r2 = cmd2.await()
            assertEquals(listOf("OK"), r2)
        }
    }
}
