package com.easyobd.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// ── Shape tokens ──
val EasyOBDShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),   // chips, badges
    small       = RoundedCornerShape(8.dp),   // small cards, buttons
    medium      = RoundedCornerShape(12.dp),  // cards (standard)
    large       = RoundedCornerShape(16.dp),  // sheets, dialogs
    extraLarge  = RoundedCornerShape(24.dp)   // FAB, hero elements
)

// ── Semantic status color set ──
// CompositionLocal so any composable can pick up the current theme's
// car-health colors without threading a parameter through the tree.
data class StatusColors(
    val healthy: Color,
    val caution: Color,
    val alarm: Color
)

val LocalStatusColors = staticCompositionLocalOf {
    StatusColors(
        healthy = StatusOk,
        caution = StatusWarn,
        alarm   = StatusAlarm
    )
}
