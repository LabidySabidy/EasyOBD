package com.easyobd.model

/** Outcome of a single threshold rule evaluated against a reading. */
enum class RuleStatus {
    HEALTHY,
    CAUTION,
    ALARM
}
