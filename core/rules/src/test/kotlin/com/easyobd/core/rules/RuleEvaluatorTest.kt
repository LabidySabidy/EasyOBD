package com.easyobd.core.rules

import com.easyobd.model.OperatingState
import com.easyobd.model.Pid
import com.easyobd.model.Reading
import com.easyobd.model.RuleStatus
import com.easyobd.model.ThresholdRule
import org.junit.Assert.assertEquals
import org.junit.Test

class RuleEvaluatorTest {

    private val evaluator = RuleEvaluator()

    @Test
    fun `healthy when value in green band`() {
        val rules = listOf(
            ThresholdRule(
                id = 1, vehicleId = 1, pid = Pid.RPM,
                operatingState = OperatingState.WARM,
                greenLow = 600.0, greenHigh = 4000.0,
                yellowLow = 400.0, yellowHigh = 5000.0,
                redLow = 0.0, redHigh = 7000.0,
                enabled = true
            )
        )
        val reading = Reading(id = 0, sessionId = 0, tsMillis = 0, pid = Pid.RPM, value = 2500.0)
        val results = evaluator.evaluate(listOf(reading), rules)
        assertEquals(RuleStatus.HEALTHY, results[0].status)
    }

    @Test
    fun `caution when value in yellow band`() {
        val rules = listOf(
            ThresholdRule(
                id = 1, vehicleId = 1, pid = Pid.RPM,
                operatingState = OperatingState.WARM,
                greenLow = 600.0, greenHigh = 4000.0,
                yellowLow = 400.0, yellowHigh = 5000.0,
                redLow = 0.0, redHigh = 7000.0,
                enabled = true
            )
        )
        val reading = Reading(id = 0, sessionId = 0, tsMillis = 0, pid = Pid.RPM, value = 4500.0)
        val results = evaluator.evaluate(listOf(reading), rules)
        assertEquals(RuleStatus.CAUTION, results[0].status)
    }

    @Test
    fun `alarm when value in red band`() {
        val rules = listOf(
            ThresholdRule(
                id = 1, vehicleId = 1, pid = Pid.RPM,
                operatingState = OperatingState.WARM,
                greenLow = 600.0, greenHigh = 4000.0,
                yellowLow = 400.0, yellowHigh = 5000.0,
                redLow = 0.0, redHigh = 7000.0,
                enabled = true
            )
        )
        val reading = Reading(id = 0, sessionId = 0, tsMillis = 0, pid = Pid.RPM, value = 7200.0)
        val results = evaluator.evaluate(listOf(reading), rules)
        assertEquals(RuleStatus.ALARM, results[0].status)
    }

    @Test
    fun `healthy when no rules match pid`() {
        val rules = listOf(
            ThresholdRule(
                id = 1, vehicleId = 1, pid = Pid.COOLANT_TEMP,
                operatingState = OperatingState.WARM,
                greenLow = 80.0, greenHigh = 100.0,
                yellowLow = 70.0, yellowHigh = 110.0,
                redLow = 0.0, redHigh = 120.0,
                enabled = true
            )
        )
        val reading = Reading(id = 0, sessionId = 0, tsMillis = 0, pid = Pid.RPM, value = 5000.0)
        val results = evaluator.evaluate(listOf(reading), rules)
        assertEquals(RuleStatus.HEALTHY, results[0].status)
    }

    @Test
    fun `skips disabled rules`() {
        val rules = listOf(
            ThresholdRule(
                id = 1, vehicleId = 1, pid = Pid.RPM,
                operatingState = OperatingState.WARM,
                greenLow = 600.0, greenHigh = 4000.0,
                yellowLow = 400.0, yellowHigh = 5000.0,
                redLow = 0.0, redHigh = 7000.0,
                enabled = false
            )
        )
        val reading = Reading(id = 0, sessionId = 0, tsMillis = 0, pid = Pid.RPM, value = 6800.0)
        val results = evaluator.evaluate(listOf(reading), rules)
        assertEquals(RuleStatus.HEALTHY, results[0].status) // disabled rule = healthy
    }

    @Test
    fun `multiple readings matched against multiple rules`() {
        val rules = listOf(
            ThresholdRule(
                id = 1, vehicleId = 1, pid = Pid.RPM,
                operatingState = OperatingState.WARM,
                greenLow = 600.0, greenHigh = 4000.0,
                yellowLow = 400.0, yellowHigh = 5000.0,
                redLow = 0.0, redHigh = 7000.0, enabled = true
            ),
            ThresholdRule(
                id = 2, vehicleId = 1, pid = Pid.COOLANT_TEMP,
                operatingState = OperatingState.WARM,
                greenLow = 80.0, greenHigh = 100.0,
                yellowLow = 70.0, yellowHigh = 110.0,
                redLow = 0.0, redHigh = 120.0, enabled = true
            )
        )
        val readings = listOf(
            Reading(id = 0, sessionId = 0, tsMillis = 0, pid = Pid.RPM, value = 2500.0),
            Reading(id = 1, sessionId = 0, tsMillis = 0, pid = Pid.COOLANT_TEMP, value = 115.0),
        )
        val results = evaluator.evaluate(readings, rules)
        assertEquals(RuleStatus.HEALTHY, results[0].status)
        assertEquals(RuleStatus.CAUTION, results[1].status) // 115 > greenHigh=100, < yellowHigh=110
    }
}
