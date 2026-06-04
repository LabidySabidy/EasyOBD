package com.easyobd.core.rules

import com.easyobd.model.Reading
import com.easyobd.model.RuleEvaluation
import com.easyobd.model.RuleStatus
import com.easyobd.model.ThresholdRule

class RuleEvaluator {

    fun evaluate(readings: List<Reading>, rules: List<ThresholdRule>): List<RuleEvaluation> {
        val enabledRules = rules.filter { it.enabled }

        return readings.map { reading ->
            val matchingRule = enabledRules.firstOrNull { it.pid == reading.pid }
            if (matchingRule == null) {
                RuleEvaluation(
                    ruleId = 0, pid = reading.pid,
                    status = RuleStatus.HEALTHY,
                    readingValue = reading.value, explanation = null
                )
            } else {
                evaluateReading(reading, matchingRule)
            }
        }
    }

    private fun evaluateReading(reading: Reading, rule: ThresholdRule): RuleEvaluation {
        val v = reading.value
        // Bands: red < yellow < green (most restrictive is green)
        // greenLow..greenHigh = normal
        // yellowLow..greenLow and greenHigh..yellowHigh = caution
        // < redLow or > redHigh = alarm
        val status = when {
            v < rule.redLow || v > rule.redHigh -> RuleStatus.ALARM
            v < rule.yellowLow || v > rule.yellowHigh -> RuleStatus.CAUTION
            v < rule.greenLow || v > rule.greenHigh -> RuleStatus.CAUTION
            else -> RuleStatus.HEALTHY
        }
        val explanation = when (status) {
            RuleStatus.ALARM -> if (v > rule.redHigh) rule.explanationHigh else rule.explanationLow
            RuleStatus.CAUTION -> if (v > rule.greenHigh) rule.explanationHigh else rule.explanationLow
            else -> null
        }
        return RuleEvaluation(
            ruleId = rule.id, pid = reading.pid,
            status = status, readingValue = v, explanation = explanation
        )
    }
}
