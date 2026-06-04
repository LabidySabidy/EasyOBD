package com.easyobd.model

/**
 * SAE J1979 standard OBD-II PIDs.
 * Hex codes match the standard diagnostic mode 01 request bytes.
 */
enum class Pid(val hex: Int, val description: String, val unit: String) {
    // ── Limp-diagnostic channel set (Appendix A) ──
    RPM(0x0C, "Engine RPM", "rpm"),
    CALCULATED_LOAD(0x04, "Calculated Load", "%"),
    MAF(0x10, "Mass Air Flow", "g/s"),
    TIMING_ADVANCE(0x0E, "Timing Advance", "°"),
    THROTTLE_POSITION(0x11, "Throttle Position", "%"),
    COOLANT_TEMP(0x05, "Coolant Temperature", "°C"),
    INTAKE_AIR_TEMP(0x0F, "Intake Air Temperature", "°C"),
    INTAKE_MAP(0x0B, "Intake Manifold Absolute Pressure", "kPa"),
    STFT_BANK1(0x06, "Short Term Fuel Trim - Bank 1", "%"),
    LTFT_BANK1(0x07, "Long Term Fuel Trim - Bank 1", "%"),
    STFT_BANK2(0x08, "Short Term Fuel Trim - Bank 2", "%"),
    LTFT_BANK2(0x09, "Long Term Fuel Trim - Bank 2", "%"),
    VEHICLE_SPEED(0x0D, "Vehicle Speed", "km/h"),

    // ── Additional standard PIDs ──
    OBD_STANDARD(0x1C, "OBD Standard", ""),
    FUEL_PRESSURE(0x0A, "Fuel Pressure", "kPa"),
    O2_SENSOR_B1S1(0x14, "O2 Sensor Bank 1 Sensor 1", "V"),
    O2_SENSOR_B1S2(0x15, "O2 Sensor Bank 1 Sensor 2", "V"),
    O2_SENSOR_B2S1(0x18, "O2 Sensor Bank 2 Sensor 1", "V"),
    O2_SENSOR_B2S2(0x19, "O2 Sensor Bank 2 Sensor 2", "V"),
    FUEL_LEVEL(0x2F, "Fuel Level", "%"),
    BAROMETRIC_PRESSURE(0x33, "Barometric Pressure", "kPa"),
    AMBIENT_AIR_TEMP(0x46, "Ambient Air Temperature", "°C"),
    ENGINE_RUNTIME(0x1F, "Engine Runtime", "s"),
    DISTANCE_WITH_MIL(0x21, "Distance with MIL", "km"),
}
