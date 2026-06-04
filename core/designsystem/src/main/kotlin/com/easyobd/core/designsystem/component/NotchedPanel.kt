package com.easyobd.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.easyobd.core.designsystem.theme.Amber
import com.easyobd.core.designsystem.theme.HighlightInset
import com.easyobd.core.designsystem.theme.LineColor
import com.easyobd.core.designsystem.theme.Surface2

class NotchShape(private val notchSize: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val notchPx = with(density) { notchSize.toPx() }
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width - notchPx, 0f)
            lineTo(size.width, notchPx)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Notched panel — clipped top-right corner + amber cut accent.
 * CSS: clip-path(polygon(0 0, calc(100% - 16px) 0, 100% 16px, 100% 100%, 0 100%))
 * with an amber diagonal line at the cut edge.
 */
@Composable
fun NotchedPanel(
    modifier: Modifier = Modifier,
    notchSize: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    val shape = NotchShape(notchSize)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Surface2)
            .border(1.dp, LineColor, shape)
            // Amber cut accent + machined highlight drawn on top of background
            .drawBehind {
                val notchPx = notchSize.toPx()
                // Machined edge highlight (inset top, stops at notch)
                drawLine(
                    HighlightInset,
                    Offset(0f, 1.dp.toPx()),
                    Offset(size.width - notchPx, 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
                // Amber cut — diagonal at the top-right clip corner
                val cx = size.width - notchPx / 2f
                val cy = notchPx / 2f
                val halfLen = 17.dp.toPx()
                val rad = Math.toRadians(-45.0)
                val dx = (halfLen * kotlin.math.cos(rad)).toFloat()
                val dy = (halfLen * kotlin.math.sin(rad)).toFloat()
                drawLine(
                    Amber,
                    Offset(cx - dx, cy - dy),
                    Offset(cx + dx, cy + dy),
                    strokeWidth = 2.dp.toPx()
                )
            }
    ) {
        content()
    }
}

@Composable
fun NotchedPanelLarge(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    NotchedPanel(modifier = modifier, notchSize = 22.dp, content = content)
}
