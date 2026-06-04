package com.easyobd.core.obd

import com.easyobd.model.AdapterConfig
import com.easyobd.model.ConnectionInfo
import com.easyobd.model.ConnectionState
import com.easyobd.model.Dtc
import com.easyobd.model.FreezeFrame
import com.easyobd.model.Pid
import com.easyobd.model.Reading
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration

/**
 * The keystone abstraction for all vehicle data ingestion.
 *
 * Every data source — real ELM327 adapter, mock, replay — sits behind this
 * one interface. This is what makes multi-car support trivial and off-car
 * development possible.
 */
interface VehicleDataSource {

    /** Current connection state, observed by the UI. */
    val connectionState: StateFlow<ConnectionState>

    /**
     * Connect to an OBD-II adapter.
     * Returns connection info (VIN, protocol, supported PIDs) on success.
     */
    suspend fun connect(config: AdapterConfig): Result<ConnectionInfo>

    /** Return the set of PIDs this vehicle supports. */
    suspend fun supportedPids(): Set<Pid>

    /**
     * Begin streaming readings for the given channel set.
     * Emits timestamped [Reading] values at approximately [intervalHint].
     */
    fun readings(
        channels: Set<Pid>,
        intervalHint: Duration
    ): Flow<Reading>

    /** Read stored diagnostic trouble codes. */
    suspend fun readDtcs(): List<Dtc>

    /** Read the freeze-frame data snapshot associated with the most recent DTC. */
    suspend fun readFreezeFrame(): List<FreezeFrame>

    /** Disconnect from the adapter. */
    fun disconnect()
}
