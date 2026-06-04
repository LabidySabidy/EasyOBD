package com.easyobd.core.rules

import com.easyobd.model.OperatingState
import com.easyobd.model.Pid
import com.easyobd.model.Reading
import kotlin.math.sqrt

data class Outlier(
    val pid: Pid,
    val tsMillis: Long,
    val value: Double,
    val zScore: Double,
    val bin: OperatingState
)

class OutlierDetector(private val threshold: Double = 3.0) {

    /**
     * Detect outliers using z-score within the given operating state.
     * Groups readings by PID, computes mean/stddev per group,
     * flags any reading with |z| > [threshold].
     */
    fun detect(readings: List<Reading>, state: OperatingState): List<Outlier> {
        val outliers = mutableListOf<Outlier>()

        readings.groupBy { it.pid }.forEach { (pid, pidReadings) ->
            if (pidReadings.size < 2) return@forEach

            val values = pidReadings.map { it.value }
            val mean = values.sum() / values.size
            val variance = values.map { (it - mean) * (it - mean) }.sum() / (values.size - 1)
            val stddev = sqrt(variance)

            if (stddev == 0.0) return@forEach

            pidReadings.forEach { reading ->
                val z = (reading.value - mean) / stddev
                if (kotlin.math.abs(z) > threshold) {
                    outliers.add(
                        Outlier(
                            pid = pid,
                            tsMillis = reading.tsMillis,
                            value = reading.value,
                            zScore = z,
                            bin = state
                        )
                    )
                }
            }
        }

        return outliers
    }
}
