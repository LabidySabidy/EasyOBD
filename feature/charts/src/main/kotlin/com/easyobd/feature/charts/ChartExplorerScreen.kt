package com.easyobd.feature.charts

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.easyobd.core.designsystem.component.*
import com.easyobd.core.designsystem.theme.*
import com.easyobd.model.Pid
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.cartesian.decoration.HorizontalLine
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import kotlin.math.roundToInt

enum class ChartTool { CURSOR, ZOOM, OVERLAY, GRID }

@Composable
fun ChartExplorerScreen(
    sessionId: Long,
    compareSessionId: Long? = null,
    viewModel: ChartExplorerViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(sessionId) { viewModel.loadSession(sessionId) }
    LaunchedEffect(compareSessionId) {
        if (compareSessionId != null) viewModel.loadCompareSession(compareSessionId)
        else viewModel.clearCompare()
    }

    when {
        uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Amber)
        }
        uiState.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Error: ${uiState.error}", color = StatusAlarm)
        }
        uiState.pidData.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No data for this session", color = Text2)
        }
        else -> ChartExplorerContent(
            pidData = uiState.pidData,
            onBack = onBack
        )
    }
}

@Composable
private fun ChartExplorerContent(
    pidData: Map<Pid, List<Pair<Long, Float>>>,
    onBack: () -> Unit
) {
    val pidColors = mapOf(
        Pid.RPM to ChartRpm,
        Pid.CALCULATED_LOAD to ChartThr,
        Pid.COOLANT_TEMP to ChartClt,
        Pid.VEHICLE_SPEED to ChartSpd,
        Pid.THROTTLE_POSITION to ChartThr,
        Pid.MAF to ChartMaf,
        Pid.TIMING_ADVANCE to Amber2,
        Pid.LTFT_BANK1 to StatusOk,
    )

    var activeTool by remember { mutableStateOf(ChartTool.CURSOR) }
    var cursorFraction by remember { mutableFloatStateOf(Float.NaN) }
    var chartWidth by remember { mutableStateOf(1f) }
    val scrollState = rememberVicoScrollState()
    val zoomState = rememberVicoZoomState()

    // Get the first PID's timestamps for cursor position calculation
    val timestamps = remember(pidData) {
        pidData.values.firstOrNull()?.map { it.first } ?: emptyList()
    }
    val durationS = remember(timestamps) {
        if (timestamps.size < 2) 30f
        (timestamps.last() - timestamps.first()) / 1000f
    }

    // Channel toggle state
    val pids = remember(pidData) { pidData.keys.toList() }
    var enabledPids by remember { mutableStateOf(pids.take(4).toSet()) } // First 4 on by default

    // Compute cursor-indexed values
    val cursorIndex = remember(cursorFraction, timestamps) {
        if (cursorFraction.isNaN() || timestamps.isEmpty()) -1
        else (cursorFraction * (timestamps.size - 1)).roundToInt().coerceIn(0, timestamps.size - 1)
    }

    val cursorTimeSec = if (cursorIndex >= 0 && timestamps.isNotEmpty()) {
        ((timestamps[cursorIndex] - timestamps.first()) / 1000f)
    } else 0f

    val cursorValues = remember(cursorIndex, pidData) {
        pidData.mapValues { (_, data) ->
            if (cursorIndex < 0 || cursorIndex >= data.size) null
            else data[cursorIndex].second
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // App bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp, 12.dp, 14.dp, 0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Text("←", color = Text1, fontSize = 20.sp)
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        "E46 330i · Jun 1".uppercase(),
                        fontFamily = DataFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        letterSpacing = 2.2.sp,
                        color = Text3
                    )
                    Text(
                        "WOT Pull".uppercase(),
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 25.sp,
                        color = Text1
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {}) { Text("⋯", color = Text1, fontSize = 24.sp) }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp)
                    .padding(top = 11.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                // Cursor readout panel
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Surface3,
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, LineColor2)
                ) {
                    Column(modifier = Modifier.padding(12.dp, 13.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TelltaleLabel("CURSOR @", DotStatus.OFF, color = Text3)
                            Text(
                                "${"%.1f".format(cursorTimeSec)}s",
                                fontFamily = DataFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = Amber2
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 9.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            pids.take(4).forEach { pid ->
                                val v = cursorValues[pid]
                                val color = pidColors[pid] ?: Text3
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        pid.description.uppercase(),
                                        fontFamily = DataFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.8.sp,
                                        color = Text3
                                    )
                                    Text(
                                        v?.let { formatValue(pid, it) } ?: "—",
                                        fontFamily = DataFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (v != null) color else Text3
                                    )
                                }
                            }
                        }
                    }
                }

                // Health note
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Surface2,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AmberLine)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp, 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusDot(DotStatus.WARN, size = 9.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "MAF dropout under sustained WOT",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = Text1
                            )
                            Text(
                                "Actual fell 38% below expected before power cut · tap to inspect",
                                fontFamily = DataFontFamily,
                                fontSize = 10.5.sp,
                                color = Text3,
                                modifier = Modifier.padding(top = 1.dp)
                            )
                        }
                        Text("→", color = Text3, fontSize = 18.sp)
                    }
                }

                // Angular channel toggle chips (spec: .tog)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pids.forEach { pid ->
                        val color = pidColors[pid] ?: Text3
                        val isOn = pid in enabledPids
                        AngularToggle(
                            label = pidAbbrev(pid),
                            selected = isOn,
                            onClick = {
                                enabledPids = if (isOn) enabledPids - pid else enabledPids + pid
                            },
                            swatchColor = color
                        )
                    }
                }

                // Stacked charts panel with shared cursor overlay
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Surface2,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragEnd = { cursorFraction = Float.NaN },
                                    onHorizontalDrag = { _, dragAmount ->
                                        val current = if (cursorFraction.isNaN()) 0.5f else cursorFraction
                                        cursorFraction = (current + dragAmount / chartWidth.coerceAtLeast(1f))
                                            .coerceIn(0f, 1f)
                                    }
                                )
                            }
                            .onSizeChanged { chartWidth = it.width.toFloat() }
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            enabledPids.toList().forEachIndexed { index, pid ->
                                val data = pidData[pid] ?: return@forEachIndexed
                                val color = pidColors[pid] ?: Text3
                                val range = pidRange(pid)

                                if (index > 0) HorizontalDivider(color = LineColor, thickness = 0.5.dp)

                                // Per-chart header with y-axis labels
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 12.dp, top = 9.dp, bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            Modifier
                                                .width(9.dp)
                                                .height(3.dp)
                                                .background(color, RoundedCornerShape(1.dp))
                                        )
                                        Spacer(Modifier.width(7.dp))
                                        Text(
                                            pid.description,
                                            fontFamily = DataFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            letterSpacing = 0.66.sp,
                                            color = Text2
                                        )
                                    }
                                    val curVal = cursorValues[pid]
                                    val valColor = when (pid) {
                                        Pid.COOLANT_TEMP -> if (curVal != null && curVal > 108f) StatusAlarm
                                            else if (curVal != null && curVal > 104f) StatusWarn else color
                                        else -> color
                                    }
                                    Text(
                                        curVal?.let { formatValue(pid, it) } ?: "—",
                                        fontFamily = DataFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = valColor
                                    )
                                }

                                // Chart with threshold bands + y-axis labels
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(78.dp)
                                        .padding(start = 2.dp, end = 4.dp, bottom = 4.dp)
                                ) {
                                    // Y-axis labels (spec: .yl.top / .yl.bot)
                                    if (range != null) {
                                        Text(
                                            "${range.first.toInt()}",
                                            fontFamily = DataFontFamily,
                                            fontSize = 8.5.sp,
                                            color = Text3,
                                            modifier = Modifier.align(Alignment.TopStart)
                                        )
                                        Text(
                                            "${range.second.toInt()}",
                                            fontFamily = DataFontFamily,
                                            fontSize = 8.5.sp,
                                            color = Text3,
                                            modifier = Modifier.align(Alignment.BottomStart)
                                        )
                                    }

                                    PidChart(
                                        pid = pid,
                                        data = data,
                                        color = color,
                                        range = range,
                                        scrollState = scrollState,
                                        zoomState = zoomState,
                                        cursorFraction = cursorFraction,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            // X-axis time labels
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("0s", fontFamily = DataFontFamily, fontSize = 9.sp, color = Text3)
                                Text("10s", fontFamily = DataFontFamily, fontSize = 9.sp, color = Text3)
                                Text("20s", fontFamily = DataFontFamily, fontSize = 9.sp, color = Text3)
                                Text("${durationS.roundToInt()}s", fontFamily = DataFontFamily, fontSize = 9.sp, color = Text3)
                            }
                        }

                        // Shared cursor line spanning all charts (spec: .cursor)
                        if (!cursorFraction.isNaN()) {
                            Canvas(Modifier.fillMaxSize()) {
                                val x = size.width * cursorFraction
                                // Vertical amber cursor line
                                drawLine(
                                    color = Amber,
                                    start = Offset(x, 0f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1.5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f))
                                )
                            }
                        }

                        // WOT event marker (spec: .evt) — dashed amber vertical at ~17% for demo
                        Canvas(Modifier.fillMaxSize()) {
                            val x = size.width * 0.17f
                            drawLine(
                                color = Amber.copy(alpha = 0.45f),
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
                            )
                        }
                    }
                }

                Spacer(Modifier.height(80.dp))
            }
        }

        // Bottom toolbar (spec: .toolbar with .tog)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 18.dp, vertical = 18.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                ChartTool.CURSOR to "Cursor",
                ChartTool.ZOOM to "Zoom",
                ChartTool.OVERLAY to "Overlay",
                ChartTool.GRID to "Grid"
            ).forEach { (tool, label) ->
                AngularToggle(
                    label = label,
                    selected = activeTool == tool,
                    onClick = { activeTool = tool },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Per-PID chart with threshold band fills drawn behind the Vico trace.
 */
@Composable
private fun PidChart(
    pid: Pid,
    data: List<Pair<Long, Float>>,
    color: Color,
    range: Pair<Float, Float>?,
    scrollState: com.patrykandpatrick.vico.compose.cartesian.VicoScrollState,
    zoomState: com.patrykandpatrick.vico.compose.cartesian.VicoZoomState,
    cursorFraction: Float,
    modifier: Modifier = Modifier
) {
    val modelProducer = remember(data) { CartesianChartModelProducer() }

    LaunchedEffect(data) {
        modelProducer.runTransaction {
            lineModel { series(data.map { it.second }) }
        }
    }

    // Threshold band thresholds for known PIDs
    val thresholds = remember(pid) { bandThresholds(pid) }

    Box(modifier = modifier) {
        // Threshold band fills drawn behind the chart (spec: .band-ok, .band-warn, .band-alarm rects)
        if (thresholds != null && range != null) {
            Canvas(Modifier.fillMaxSize()) {
                val (minVal, maxVal) = range
                val valRange = maxVal - minVal
                if (valRange > 0) {
                    val chartHeight = size.height
                    val chartTop = 0f
                    val chartBottom = chartHeight

                    fun yFor(v: Float): Float {
                        return chartTop + (chartBottom - chartTop) * (1f - (v - minVal) / valRange)
                    }

                    // Alarm band (top, above alarmHigh)
                    drawRect(
                        color = BandAlarm,
                        topLeft = Offset(0f, yFor(thresholds.alarmHigh)),
                        size = Size(size.width, yFor(minVal) - yFor(thresholds.alarmHigh))
                    )
                    // Warn band (between warnHigh and alarmHigh)
                    drawRect(
                        color = BandWarn,
                        topLeft = Offset(0f, yFor(thresholds.warnHigh)),
                        size = Size(size.width, yFor(thresholds.alarmHigh) - yFor(thresholds.warnHigh))
                    )
                    // Warning line at warnHigh
                    drawLine(
                        color = StatusWarn.copy(alpha = 0.5f),
                        start = Offset(0f, yFor(thresholds.warnHigh)),
                        end = Offset(size.width, yFor(thresholds.warnHigh)),
                        strokeWidth = 1f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))
                    )
                    // Alarm line at alarmHigh
                    drawLine(
                        color = StatusAlarm.copy(alpha = 0.5f),
                        start = Offset(0f, yFor(thresholds.alarmHigh)),
                        end = Offset(size.width, yFor(thresholds.alarmHigh)),
                        strokeWidth = 1f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))
                    )
                }
            }
        }

        // Vico chart (transparent background so bands show through)
        CartesianChartHost(
            chart = rememberCartesianChart(
                rememberLineCartesianLayer(),
                startAxis = VerticalAxis.rememberStart(title = { "" }),
                bottomAxis = HorizontalAxis.rememberBottom(title = { "" }),
            ),
            modelProducer = modelProducer,
            scrollState = scrollState,
            zoomState = zoomState,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// ── Threshold band data ──
private data class BandThresholds(val warnHigh: Float, val alarmHigh: Float)

private fun bandThresholds(pid: Pid): BandThresholds? = when (pid) {
    Pid.COOLANT_TEMP -> BandThresholds(warnHigh = 108f, alarmHigh = 112f)
    else -> null
}

// ── Y-axis range per PID ──
private fun pidRange(pid: Pid): Pair<Float, Float>? = when (pid) {
    Pid.RPM -> 0f to 7000f
    Pid.THROTTLE_POSITION -> 0f to 100f
    Pid.CALCULATED_LOAD -> 0f to 100f
    Pid.COOLANT_TEMP -> 80f to 115f
    Pid.MAF -> 0f to 50f
    Pid.VEHICLE_SPEED -> 0f to 200f
    Pid.TIMING_ADVANCE -> -10f to 40f
    Pid.LTFT_BANK1 -> -25f to 25f
    else -> null
}

// ── PID abbreviation for toggle chips (spec: RPM / THR / CLT / MAF) ──
private fun pidAbbrev(pid: Pid): String = when (pid) {
    Pid.RPM -> "RPM"
    Pid.THROTTLE_POSITION -> "THR"
    Pid.COOLANT_TEMP -> "CLT"
    Pid.MAF -> "MAF"
    Pid.VEHICLE_SPEED -> "SPD"
    Pid.CALCULATED_LOAD -> "LOAD"
    Pid.TIMING_ADVANCE -> "TIM"
    Pid.LTFT_BANK1 -> "LTFT"
    else -> pid.name.take(4)
}

private fun formatValue(pid: Pid, value: Float): String = when (pid) {
    Pid.RPM -> "%,.0f".format(value)
    Pid.COOLANT_TEMP -> "%.0f °C".format(value)
    Pid.THROTTLE_POSITION -> "%.0f %%".format(value)
    Pid.VEHICLE_SPEED -> "%.0f km/h".format(value)
    Pid.MAF -> "%.1f g/s".format(value)
    Pid.CALCULATED_LOAD -> "%.0f %%".format(value)
    Pid.TIMING_ADVANCE -> "%.1f°".format(value)
    else -> "%.1f".format(value)
}
