package com.easyobd.feature.trends

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.easyobd.core.designsystem.component.*
import com.easyobd.core.designsystem.theme.*
import com.easyobd.model.Pid
import com.easyobd.model.RuleStatus

enum class TrendRange(val label: String, val ms: Long) {
    WEEK("Week", 7L * 24 * 60 * 60 * 1000),
    MONTH("Month", 30L * 24 * 60 * 60 * 1000),
    SIX_MONTH("6 Month", 180L * 24 * 60 * 60 * 1000)
}

@Composable
fun TrendsScreen(viewModel: TrendsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var range by remember { mutableStateOf(TrendRange.MONTH) }

    LaunchedEffect(range) {
        viewModel.setRange(range.ms)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp, 20.dp, 18.dp, 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Component health".uppercase(), fontFamily = DataFontFamily,
                    fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 2.2.sp, color = Text3)
                Text("Trends".uppercase(), fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold, fontSize = 40.sp, lineHeight = 40.sp, color = Text1)
            }
            FilterChip(selected = true, onClick = {},
                label = { Text(uiState.vehicleName, fontFamily = DataFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberDim, selectedLabelColor = Amber2))
        }

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Amber)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                SegmentedControl(
                    options = TrendRange.entries.map { it.label },
                    selectedIndex = TrendRange.entries.indexOf(range),
                    onSelect = { range = TrendRange.entries[it] },
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.trends.isEmpty()) {
                    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        Text("No trend data yet — record sessions first", color = Text3)
                    }
                } else {
                    val trends = uiState.trends.take(4)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        trends.take(2).forEach { TrendTile(it, Modifier.weight(1f)) }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        trends.drop(2).take(2).forEach { TrendTile(it, Modifier.weight(1f)) }
                    }

                    val attention = trends.filter { it.status != RuleStatus.HEALTHY }
                    if (attention.isNotEmpty()) {
                        SectionLabel("Areas of attention")
                        attention.forEach { trend ->
                            val dotStatus = when (trend.status) {
                                RuleStatus.HEALTHY -> DotStatus.OK
                                RuleStatus.CAUTION -> DotStatus.WARN
                                RuleStatus.ALARM -> DotStatus.ALARM
                            }
                            NotchedPanel(Modifier.fillMaxWidth(), notchSize = 16.dp) {
                                Row(Modifier.fillMaxWidth().padding(13.dp, 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatusDot(dotStatus, size = 11.dp)
                                    Spacer(Modifier.width(11.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(pidLabel(trend.pid), fontFamily = DisplayFontFamily,
                                            fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Text1)
                                        Text("Outside threshold range", fontFamily = DataFontFamily,
                                            fontSize = 10.5.sp, color = Text3, modifier = Modifier.padding(top = 2.dp))
                                    }
                                    Text("→", color = Text3, fontSize = 17.sp)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(90.dp))
            }
        }
    }
}

@Composable
private fun TrendTile(trend: TrendsViewModel.PidTrend, modifier: Modifier = Modifier) {
    val dotStatus = when (trend.status) {
        RuleStatus.HEALTHY -> DotStatus.OK
        RuleStatus.CAUTION -> DotStatus.WARN
        RuleStatus.ALARM -> DotStatus.ALARM
    }
    val color = when (trend.status) {
        RuleStatus.HEALTHY -> StatusOk
        RuleStatus.CAUTION -> StatusWarn
        RuleStatus.ALARM -> StatusAlarm
    }
    NotchedPanel(modifier = modifier, notchSize = 16.dp) {
        Column(Modifier.padding(13.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(pidLabel(trend.pid).uppercase(), fontFamily = DataFontFamily, fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp, letterSpacing = 1.0.sp, color = Text3)
                StatusDot(dotStatus)
            }
            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 4.dp)) {
                Text(formatTrendValue(trend.latestValue, trend.pid), fontFamily = DataFontFamily,
                    fontWeight = FontWeight.Bold, fontSize = 27.sp, lineHeight = 27.sp,
                    color = if (trend.status == RuleStatus.HEALTHY) Text1 else color)
                Spacer(Modifier.width(3.dp))
                Text(trend.pid.unit, fontFamily = DataFontFamily, fontSize = 11.sp, color = Text3, modifier = Modifier.padding(bottom = 2.dp))
            }
            Box(Modifier.fillMaxWidth().padding(top = 6.dp).height(32.dp).drawBehind {
                val path = Path().apply {
                    moveTo(0f, size.height * 0.75f); lineTo(size.width * 0.25f, size.height * 0.72f)
                    lineTo(size.width * 0.5f, size.height * 0.63f); lineTo(size.width * 0.75f, size.height * 0.5f)
                    lineTo(size.width, size.height * 0.25f)
                }
                drawPath(path, color, style = Stroke(width = 2.dp.toPx()))
            })
            Text(if (trend.status != RuleStatus.HEALTHY) "▲ vs avg" else "— stable, in band",
                fontFamily = DataFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp,
                color = if (trend.status != RuleStatus.HEALTHY) color else Text3, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text.uppercase(), fontFamily = DataFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp, letterSpacing = 2.2.sp, color = Text3,
        modifier = Modifier.padding(start = 2.dp, top = 8.dp, bottom = 4.dp))
}

private fun pidLabel(pid: Pid) = when (pid) {
    Pid.RPM -> "Engine RPM"; Pid.COOLANT_TEMP -> "Coolant Peak"
    Pid.MAF -> "MAF"; Pid.THROTTLE_POSITION -> "Throttle"
    Pid.VEHICLE_SPEED -> "Speed"; Pid.LTFT_BANK1 -> "LTFT"
    else -> pid.description
}

private fun formatTrendValue(value: Double, pid: Pid): String = when (pid) {
    Pid.RPM -> "%,.0f".format(value); Pid.COOLANT_TEMP -> "%.0f".format(value)
    Pid.VEHICLE_SPEED -> "%.0f".format(value); Pid.MAF -> "%.1f".format(value)
    else -> if (value >= 10) "%.1f".format(value) else "%.2f".format(value)
}
