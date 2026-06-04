package com.easyobd.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.ui.graphics.vector.ImageVector

enum class EasyOBDTabs(
    val label: String,
    val icon: ImageVector
) {
    Garage(
        label = "Garage",
        icon = Icons.Filled.DirectionsCar
    ),
    Sessions(
        label = "Sessions",
        icon = Icons.Filled.DocumentScanner
    ),
    Trends(
        label = "Trends",
        icon = Icons.AutoMirrored.Filled.TrendingUp
    ),
    Settings(
        label = "Settings",
        icon = Icons.Filled.Settings
    )
}
