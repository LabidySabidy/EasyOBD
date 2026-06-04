package com.easyobd.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

// ── Graphite machined-panel dark scheme ──
private val InstrumentDarkScheme = darkColorScheme(
    primary             = Amber,
    onPrimary           = OnAmber,
    primaryContainer    = AmberDim,
    onPrimaryContainer  = Amber2,
    secondary           = Text2,
    onSecondary         = Surface0,
    secondaryContainer  = Surface4,
    onSecondaryContainer = Text1,
    tertiary            = Amber,
    onTertiary          = OnAmber,
    tertiaryContainer   = AmberDim,
    onTertiaryContainer = Amber2,
    error               = StatusAlarm,
    onError             = Surface0,
    errorContainer      = StatusAlarmDim,
    onErrorContainer    = StatusAlarm,

    surfaceDim          = Surface0,
    surface             = Surface1,
    surfaceBright       = Surface2,
    surfaceContainerLowest  = Surface0,
    surfaceContainerLow     = Surface1,
    surfaceContainer        = Surface2,
    surfaceContainerHigh    = Surface3,
    surfaceContainerHighest = Surface4,

    onSurface           = Text1,
    onSurfaceVariant    = Text2,
    outline             = LineColor2,
    outlineVariant      = LineColor,
    inverseSurface      = Text2,
    inverseOnSurface    = Surface0,
    inversePrimary      = Amber,
    scrim               = Surface0,
    background          = Surface0
)

// ── Theme composable ──
@Composable
fun EasyOBDTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = InstrumentDarkScheme

    CompositionLocalProvider(
        LocalStatusColors provides StatusColors(
            healthy = StatusOk,
            caution = StatusWarn,
            alarm   = StatusAlarm
        )
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = EasyOBDTypography,
            shapes      = EasyOBDShapes,
            content     = content
        )
    }
}
