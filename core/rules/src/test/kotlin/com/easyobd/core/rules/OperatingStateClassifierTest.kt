package com.easyobd.core.rules

import com.easyobd.model.OperatingState
import org.junit.Assert.assertEquals
import org.junit.Test

class OperatingStateClassifierTest {

    private val classifier = OperatingStateClassifier()

    @Test
    fun `idle at low rpm and speed`() {
        assertEquals(OperatingState.IDLE, classifier.classify(800.0, 15.0, 85.0))
    }

    @Test
    fun `cruise at mid rpm and load`() {
        assertEquals(OperatingState.CRUISE, classifier.classify(2500.0, 45.0, 90.0))
    }

    @Test
    fun `wot at high load`() {
        assertEquals(OperatingState.WOT, classifier.classify(5500.0, 95.0, 92.0))
    }

    @Test
    fun `wot at high rpm with moderate load but throttle heavy`() {
        assertEquals(OperatingState.WOT, classifier.classify(6000.0, 70.0, 90.0))
    }

    @Test
    fun `cold when coolant temp low`() {
        assertEquals(OperatingState.COLD, classifier.classify(1200.0, 20.0, 35.0))
    }

    @Test
    fun `warm when coolant temp normal and outside cruise band`() {
        // 4200 RPM, 20% load, 85°C → RPM too high for IDLE, CRUISE RPM max is 4000
        assertEquals(OperatingState.WARM, classifier.classify(4200.0, 20.0, 85.0))
    }

    @Test
    fun `cold takes priority over idle`() {
        // Low RPM + cold coolant → COLD, not IDLE
        assertEquals(OperatingState.COLD, classifier.classify(600.0, 12.0, 30.0))
    }
}
