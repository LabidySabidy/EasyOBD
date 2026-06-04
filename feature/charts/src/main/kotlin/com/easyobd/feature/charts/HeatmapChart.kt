package com.easyobd.feature.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easyobd.model.Pid
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import kotlin.math.max
import kotlin.math.min

/**
 * RPM × Load 2D heatmap — the diagnostic bread-and-butter.
 *
 * Bins data points into a grid, colors by density (blue→green→yellow→red).
 * Operating-state zones overlaid: idle (low RPM, low load), cruise (mid),
 * WOT (high load).
 */
@Composable
fun HeatmapChart(
    rpmLoadData: List<Pair<Float, Float>>, // (RPM, Load%) pairs
    modifier: Modifier = Modifier
) {
    val gridSize = 50

    // Bin data
    val heatmap = remember(rpmLoadData) {
        buildHeatmap(rpmLoadData, gridSize)
    }

    val maxDensity = heatmap.maxOfOrNull { row -> row.maxOrNull() ?: 0 } ?: 1

    Canvas(modifier = modifier.fillMaxWidth().height(300.dp)) {
        val cellW = size.width / gridSize
        val cellH = size.height / gridSize

        // Draw heatmap cells
        for (x in 0 until gridSize) {
            for (y in 0 until gridSize) {
                val density = heatmap[x][y]
                if (density > 0) {
                    val t = (density.toFloat() / maxDensity).coerceIn(0f, 1f)
                    drawRect(
                        color = heatColor(t),
                        topLeft = Offset(x * cellW, (gridSize - 1 - y) * cellH),
                        size = Size(cellW, cellH)
                    )
                }
            }
        }

        // Operating-state overlays
        drawOperatingZones(gridSize, cellW, cellH)
    }

    // Legend
    HeatmapLegend(maxDensity)
}

private fun buildHeatmap(
    data: List<Pair<Float, Float>>,
    gridSize: Int
): Array<IntArray> {
    val grid = Array(gridSize) { IntArray(gridSize) }

    for ((rpm, load) in data) {
        val x = ((rpm / 7000f) * (gridSize - 1)).toInt().coerceIn(0, gridSize - 1)
        val y = ((load / 100f) * (gridSize - 1)).toInt().coerceIn(0, gridSize - 1)
        grid[x][y]++
    }

    return grid
}

private fun heatColor(t: Float): Color {
    // Blue (cold) → Green → Yellow → Red (hot)
    return when {
        t < 0.25f -> Color(
            red = 0f,
            green = t * 4f,
            blue = 1f - t * 2f
        )
        t < 0.5f -> Color(
            red = (t - 0.25f) * 4f,
            green = 1f,
            blue = 0f
        )
        t < 0.75f -> Color(
            red = 1f,
            green = 1f - (t - 0.5f) * 4f,
            blue = 0f
        )
        else -> Color(
            red = 1f,
            green = 0f,
            blue = 0f
        )
    }
}

private fun DrawScope.drawOperatingZones(
    gridSize: Int,
    cellW: Float,
    cellH: Float
) {
    val w = gridSize * cellW
    val h = gridSize * cellH

    // Idle zone (RPM < 1000, Load < 25%)
    val idleRpmX = (1000f / 7000f * w)
    val idleLoadY = (1f - 25f / 100f) * h
    drawRect(
        color = Color.White.copy(alpha = 0.05f),
        topLeft = Offset(0f, idleLoadY),
        size = Size(idleRpmX, h - idleLoadY)
    )

    // WOT zone (Load > 80%)
    val wotY = (1f - 80f / 100f) * h
    drawRect(
        color = Color.Red.copy(alpha = 0.05f),
        topLeft = Offset(0f, 0f),
        size = Size(w, wotY)
    )
}

@Composable
private fun HeatmapLegend(maxDensity: Int) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        Text(
            text = "RPM × Load Heatmap",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 10.sp
        )
        Text(
            text = "X: 0–7000 RPM, Y: 0–100% Load · Max density: $maxDensity pts",
            color = Color.White.copy(alpha = 0.4f),
            fontSize = 9.sp
        )
    }
}
