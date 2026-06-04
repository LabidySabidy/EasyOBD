package com.easyobd.feature.dtc

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.easyobd.core.designsystem.component.*
import com.easyobd.core.designsystem.theme.*

@Composable
fun DtcScreen(
    sessionId: Long = 0,
    viewModel: DtcViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(sessionId) {
        viewModel.loadDtc(sessionId)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp, 12.dp, 22.dp, 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Text("←", color = Text1, fontSize = 20.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Text(
                text = "${uiState.vehicleName} · ${uiState.sessionLabel}".uppercase(),
                fontFamily = DataFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 2.2.sp,
                color = Text3
            )
            Text(
                "Diagnostics",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 40.sp,
                lineHeight = 40.sp,
                color = Text1
            )

            SectionLabel("${uiState.dtcs.size} stored codes")

            if (uiState.dtcs.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    Text("No DTCs stored for this session", color = Text3)
                }
            } else {
                uiState.dtcs.forEachIndexed { index, dtc ->
                    val isExpanded = uiState.expandedCode == dtc.code || (uiState.expandedCode == null && index == 0)
                    val statusDot = when (dtc.status) {
                        "STORED" -> DotStatus.WARN
                        "PENDING" -> DotStatus.OFF
                        "PERMANENT" -> DotStatus.ALARM
                        else -> DotStatus.OFF
                    }

                    if (isExpanded) {
                        // Expanded DTC with freeze frame
                        NotchedPanel(
                            modifier = Modifier.fillMaxWidth().border(1.dp, AmberLine, NotchShape(16.dp)),
                            notchSize = 16.dp
                        ) {
                            Column(modifier = Modifier.padding(15.dp, 15.dp, 15.dp, 16.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                    Column {
                                        Text(dtc.code, fontFamily = DataFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Amber2)
                                        Text(dtc.description, fontFamily = DisplayFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Text1, modifier = Modifier.padding(top = 5.dp))
                                        Text("Code stored during this session", fontFamily = DataFontFamily, fontSize = 11.sp, color = Text3, modifier = Modifier.padding(top = 3.dp))
                                    }
                                    StatusPill(dtc.status.lowercase().replaceFirstChar { it.uppercase() }, statusDot)
                                }

                                // Freeze frame (real data from DB)
                                val dtcFrames = uiState.freezeFrames[dtc.code]
                                if (dtcFrames != null && dtcFrames.isNotEmpty()) {
                                    Text("Freeze frame · conditions at fault".uppercase(), fontFamily = DataFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 1.0.sp, color = Text3, modifier = Modifier.padding(top = 14.dp, bottom = 8.dp))
                                    FreezeFrameGrid(dtcFrames)
                                }

                                // Legend
                                Row(Modifier.padding(top = 11.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    LegendItem("In band", DotStatus.OK)
                                    LegendItem("Caution", DotStatus.WARN)
                                    LegendItem("Alarm · vs rule", DotStatus.ALARM)
                                }
                            }
                        }
                    } else {
                        // Collapsed DTC
                        Surface(Modifier.fillMaxWidth(), color = Surface2, shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.padding(15.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                    Column {
                                        Text(dtc.code, fontFamily = DataFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Text1)
                                        Text(dtc.description, fontFamily = DisplayFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Text1, modifier = Modifier.padding(top = 5.dp))
                                    }
                                    StatusPill(dtc.status.lowercase().replaceFirstChar { it.uppercase() }, statusDot)
                                }
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 13.dp).clickable { viewModel.toggleExpand(dtc.code) },
                                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("View freeze frame", fontFamily = DataFontFamily, fontSize = 11.sp, color = Text3)
                                    Text("→", color = Text3, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Open-loop caveat
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("!", color = Amber, fontSize = 14.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Trims freeze open-loop at WOT — read the lean story in the approach, not the pull.",
                    fontFamily = DataFontFamily,
                    fontSize = 10.5.sp,
                    color = Text3,
                    lineHeight = 16.sp
                )
            }

            // Clear Codes button
            TextButton(
                onClick = { /* destructive */ },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = StatusAlarm)
            ) {
                Text(
                    "Clear Codes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.3.sp
                )
            }
        }
    }
}

@Composable
private fun FreezeFrameGrid(frames: List<com.easyobd.core.database.entity.FreezeFrameEntity>) {
    val items = frames.take(6)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(LineColor)
    ) {
        items.chunked(2).forEachIndexed { rowIdx, row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEachIndexed { colIdx, frame ->
                    val pid = try { com.easyobd.model.Pid.valueOf(frame.pid) } catch (_: Exception) { null }
                    val thresholdResult = evaluateThreshold(pid, frame.value)
                    val label = buildFreezeLabel(pid, thresholdResult)
                    val valueColor = when (thresholdResult) {
                        DotStatus.ALARM -> StatusAlarm
                        DotStatus.WARN -> StatusWarn
                        else -> pidColor(pid)
                    }
                    val value = formatFreezeValue(frame.value, pid)
                    FreezeCell(label, value, valueColor, modifier = Modifier.weight(1f))
                    if (colIdx < row.size - 1) {
                        Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(LineColor))
                    }
                }
                if (row.size < 2) {
                    Box(modifier = Modifier.weight(1f).background(Surface1).padding(10.dp, 12.dp))
                }
            }
            if (rowIdx < items.chunked(2).size - 1) {
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(LineColor))
            }
        }
    }
}

private fun evaluateThreshold(pid: com.easyobd.model.Pid?, value: Double): DotStatus = when (pid) {
    com.easyobd.model.Pid.COOLANT_TEMP -> when {
        value > 112 -> DotStatus.ALARM
        value > 108 -> DotStatus.ALARM
        value > 104 -> DotStatus.WARN
        else -> DotStatus.OK
    }
    com.easyobd.model.Pid.MAF -> when {
        value < 15 -> DotStatus.ALARM  // Below expected at WOT
        else -> DotStatus.OK
    }
    com.easyobd.model.Pid.RPM -> when {
        value > 6500 -> DotStatus.ALARM
        else -> DotStatus.OK
    }
    else -> DotStatus.OK
}

private fun buildFreezeLabel(pid: com.easyobd.model.Pid?, status: DotStatus): String {
    val base = pid?.description?.uppercase() ?: ""
    return when (status) {
        DotStatus.ALARM -> "$base · LOW"
        DotStatus.WARN -> "$base"
        else -> base
    }
}

@Composable
private fun FreezeCell(
    label: String,
    value: String,
    valueColor: Color = Text1,
    modifier: Modifier = Modifier
) {
    // Rule-colored left-edge bar (spec: alarm red inset, warn amber inset, ok no bar)
    val leftBarColor = when {
        label.contains("LOW") || label.contains("HIGH") -> StatusAlarm
        else -> Color.Transparent
    }
    val labelColor = when {
        label.contains("LOW") || label.contains("HIGH") -> StatusAlarm
        valueColor == StatusWarn -> StatusWarn
        else -> Text3
    }
    val actualLabel = label.replace(" · LOW", "").replace(" · HIGH", "")

    Box(
        modifier = modifier
            .background(Surface1)
            .drawBehind {
                if (leftBarColor != Color.Transparent) {
                    drawRect(
                        leftBarColor,
                        topLeft = Offset(0f, 0f),
                        size = Size(2.dp.toPx(), size.height),
                    )
                }
            }
            .padding(start = if (leftBarColor != Color.Transparent) 12.dp else 10.dp, top = 12.dp, end = 10.dp, bottom = 12.dp)
    ) {
        Column {
            Text(actualLabel, fontFamily = DataFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 9.5.sp, letterSpacing = 0.95.sp, color = labelColor)
            Text(value, fontFamily = DataFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = valueColor, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
private fun LegendItem(label: String, status: DotStatus) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        StatusDot(status, size = 7.dp)
        Text(
            label,
            fontFamily = DataFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.5.sp,
            letterSpacing = 0.38.sp,
            color = Text3
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        fontFamily = DataFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 2.2.sp,
        color = Text3,
        modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
    )
}

private fun pidColor(pid: com.easyobd.model.Pid?) = when (pid) {
    com.easyobd.model.Pid.RPM -> ChartRpm
    com.easyobd.model.Pid.CALCULATED_LOAD -> ChartThr
    com.easyobd.model.Pid.MAF -> ChartMaf
    com.easyobd.model.Pid.COOLANT_TEMP -> ChartClt
    com.easyobd.model.Pid.THROTTLE_POSITION -> ChartThr
    com.easyobd.model.Pid.VEHICLE_SPEED -> ChartSpd
    else -> Text1
}

private fun formatFreezeValue(value: Double, pid: com.easyobd.model.Pid?) = when (pid) {
    com.easyobd.model.Pid.RPM -> "%,.0f".format(value)
    com.easyobd.model.Pid.COOLANT_TEMP -> "%.0f °C".format(value)
    com.easyobd.model.Pid.THROTTLE_POSITION -> "%.0f %%".format(value)
    com.easyobd.model.Pid.VEHICLE_SPEED -> "%.0f km/h".format(value)
    com.easyobd.model.Pid.MAF -> "%.1f g/s".format(value)
    com.easyobd.model.Pid.CALCULATED_LOAD -> "%.0f %%".format(value)
    else -> "%.1f".format(value)
}
