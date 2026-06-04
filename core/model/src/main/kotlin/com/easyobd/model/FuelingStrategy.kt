package com.easyobd.model

/** How the ECU measures air mass. Affects how fuel trim rules are interpreted. */
enum class FuelingStrategy {
    /** Mass Air Flow sensor — vacuum leaks shift fuel trims. */
    MAF,

    /** Speed-density (MAP/IAT/RPM) — vacuum leaks raise idle without shifting trims. */
    SPEED_DENSITY
}
