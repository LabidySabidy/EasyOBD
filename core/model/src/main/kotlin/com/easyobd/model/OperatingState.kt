package com.easyobd.model

/**
 * Classified operating state of the engine at a given moment.
 * Used to gate threshold rules so they only fire in the correct context.
 */
enum class OperatingState {
    /** RPM ~600-1000, TPS < 2%, vehicle speed 0. */
    IDLE,

    /** Partial throttle, closed-loop, moderate load. */
    CRUISE,

    /** TPS > ~90% or calculated load near 100%. */
    WOT,

    /** Coolant temperature below normal operating range. */
    COLD,

    /** Coolant temperature in normal operating range. */
    WARM
}
