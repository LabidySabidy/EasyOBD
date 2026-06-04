package com.easyobd.model

sealed class ConnectionState {
    /** Not connected to any adapter. */
    data object Disconnected : ConnectionState()

    /** Attempting to establish a connection. */
    data object Connecting : ConnectionState()

    /** Successfully connected. Holds the adapter's reported info. */
    data class Connected(val info: ConnectionInfo) : ConnectionState()

    /** Connection failed or was lost. */
    data class Error(val message: String) : ConnectionState()
}
