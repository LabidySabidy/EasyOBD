package com.easyobd.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "threshold_rules",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicle_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vehicle_id")]
)
data class ThresholdRuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "vehicle_id")
    val vehicleId: Long,

    val pid: String,              // Pid enum name

    @ColumnInfo(name = "operating_state")
    val operatingState: String,   // OperatingState enum name

    @ColumnInfo(name = "green_low")
    val greenLow: Double,

    @ColumnInfo(name = "green_high")
    val greenHigh: Double,

    @ColumnInfo(name = "yellow_low")
    val yellowLow: Double,

    @ColumnInfo(name = "yellow_high")
    val yellowHigh: Double,

    @ColumnInfo(name = "red_low")
    val redLow: Double,

    @ColumnInfo(name = "red_high")
    val redHigh: Double,

    @ColumnInfo(name = "explanation_high")
    val explanationHigh: String? = null,

    @ColumnInfo(name = "explanation_low")
    val explanationLow: String? = null,

    val enabled: Boolean = true
)
