package com.easyobd.model

enum class DtcStatus {
    STORED,     // Confirmed fault code (MIL on)
    PENDING,    // Detected once, awaiting confirmation
    PERMANENT   // Cannot be cleared via OBD (requires repair + drive cycles)
}
