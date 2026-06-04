package com.easyobd.core.rules

import com.easyobd.model.OperatingState
import com.easyobd.model.Pid
import com.easyobd.model.Reading
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OutlierDetectorTest {

    private val detector = OutlierDetector()

    @Test
    fun `no outliers in uniform data`() {
        val readings = (0..99).map { i ->
            Reading(id = i.toLong(), sessionId = 0, tsMillis = i * 100L,
                pid = Pid.RPM, value = 2500.0 + Math.sin(i * 0.1) * 10)
        }
        val outliers = detector.detect(readings, OperatingState.CRUISE)
        assertTrue(outliers.isEmpty())
    }

    @Test
    fun `detects outliers far from mean`() {
        val normal = (0..18).map { i ->
            Reading(id = i.toLong(), sessionId = 0, tsMillis = i * 100L,
                pid = Pid.RPM, value = 2500.0 + Math.sin(i * 0.3) * 50)
        }
        val outlier = Reading(id = 99, sessionId = 0, tsMillis = 9900L,
            pid = Pid.RPM, value = 7000.0)
        val readings = normal + outlier

        val outliers = detector.detect(readings, OperatingState.WARM)
        assertEquals(1, outliers.size)
        assertEquals(7000.0, outliers[0].value, 0.01)
        assertEquals(Pid.RPM, outliers[0].pid)
        assertTrue(outliers[0].zScore > 3.0)
    }

    @Test
    fun `multiple pids handled independently`() {
        val rpmReadings = (0..19).map { i ->
            Reading(id = i.toLong(), sessionId = 0, tsMillis = i * 100L,
                pid = Pid.RPM, value = 2500.0 + Math.sin(i * 0.4) * 100)
        }
        val loadReadings = (0..19).map { i ->
            Reading(id = (20 + i).toLong(), sessionId = 0, tsMillis = i * 100L,
                pid = Pid.CALCULATED_LOAD, value = 45.0 + Math.sin(i * 0.4) * 3)
        }
        val loadOutlier = Reading(id = 100, sessionId = 0, tsMillis = 5000L,
            pid = Pid.CALCULATED_LOAD, value = 15.0) // far from ~45

        val all = rpmReadings + loadReadings + loadOutlier
        val outliers = detector.detect(all, OperatingState.CRUISE)
        assertEquals(1, outliers.size)
        assertEquals(Pid.CALCULATED_LOAD, outliers[0].pid)
    }

    @Test
    fun `empty input returns empty`() {
        assertTrue(detector.detect(emptyList(), OperatingState.WARM).isEmpty())
    }

    @Test
    fun `single reading returns empty`() {
        val r = Reading(id = 0, sessionId = 0, tsMillis = 0, pid = Pid.RPM, value = 2500.0)
        assertTrue(detector.detect(listOf(r), OperatingState.WARM).isEmpty())
    }
}
