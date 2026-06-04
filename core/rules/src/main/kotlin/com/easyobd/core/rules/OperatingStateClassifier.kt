package com.easyobd.core.rules

import com.easyobd.model.OperatingState

class OperatingStateClassifier {

    /**
     * Classify engine operating state from RPM, load, and coolant temperature.
     *
     * Priority: COLD > WOT > IDLE > CRUISE > WARM
     * - COLD: coolant < 70°C
     * - WOT: load > 80%
     * - IDLE: RPM < 1000 AND load < 25%
     * - CRUISE: RPM 1000-4000 OR load 25-80%
     * - WARM: default catch-all
     */
    fun classify(rpm: Double, load: Double, coolantTemp: Double): OperatingState {
        return when {
            coolantTemp < 70.0 -> OperatingState.COLD
            load > 80.0 || rpm > 5500.0 -> OperatingState.WOT
            rpm < 1000.0 && load < 25.0 -> OperatingState.IDLE
            rpm in 1000.0..4000.0 && load in 25.0..80.0 -> OperatingState.CRUISE
            else -> OperatingState.WARM
        }
    }
}
