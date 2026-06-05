package com.easyobd.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,
    val make: String,
    val model: String,
    val year: Int,

    @ColumnInfo(name = "engine_code")
    val engineCode: String,

    @ColumnInfo(name = "profile_id")
    val profileId: String,

    @ColumnInfo(name = "photo_uri")
    val photoUri: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,  // epoch millis

    // ── Connection profile (PRD v2.0 G2) ──
    @ColumnInfo(name = "adapter_address")
    val adapterAddress: String? = null,  // BT MAC, BLE address, or WiFi host:port

    @ColumnInfo(name = "adapter_type")
    val adapterType: String? = null,  // BT_CLASSIC | BLE | WIFI

    @ColumnInfo(name = "protocol_override")
    val protocolOverride: String? = null,  // AUTO | ISO_9141_2 | ISO_15765_4_CAN | ...

    @ColumnInfo(name = "auto_connect")
    val autoConnect: Boolean = false,

    @ColumnInfo(name = "default_channels_json")
    val defaultChannelsJson: String? = null  // JSON array of PID names for default channel set
)
