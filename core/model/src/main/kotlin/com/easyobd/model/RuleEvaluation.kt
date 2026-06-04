package com.easyobd.model

/** Result of evaluating a threshold rule against a single reading. */
data class RuleEvaluation(
    val ruleId: Long,
    val pid: Pid,
    val status: RuleStatus,
    val readingValue: Double,
    val explanation: String?
)
