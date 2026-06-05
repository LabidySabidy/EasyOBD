package com.easyobd.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sessions",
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
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "vehicle_id")
    val vehicleId: Long,

    @ColumnInfo(name = "started_at")
    val startedAt: Long,  // epoch millis

    @ColumnInfo(name = "ended_at")
    val endedAt: Long? = null,

    val label: String = "",

    val notes: String? = null,

    @ColumnInfo(name = "distance_meters")
    val distanceMeters: Double? = null,

    @ColumnInfo(name = "sample_count")
    val sampleCount: Int = 0,

    @ColumnInfo(name = "channel_set_json")
    val channelSetJson: String = "[]",  // JSON-encoded List<Pid>

    // PRD v2.0 E5 — spec cross-links (null until Phase 3 spec tables exist)
    @ColumnInfo(name = "alignment_spec_id")
    val alignmentSpecId: Long? = null,

    @ColumnInfo(name = "suspension_spec_id")
    val suspensionSpecId: Long? = null
)
