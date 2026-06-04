package com.easyobd.feature.channels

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
fun ChannelSetScreen(
    viewModel: ChannelSetViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onStartRecording: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val enabledCount = uiState.channels.count { it.enabled }
    val hz = (1000f / 115f * enabledCount).toInt() // approximate Hz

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
            Spacer(Modifier.width(8.dp))
            FilterChip(
                selected = true,
                onClick = {},
                label = {
                    Text(uiState.vehicleName, fontFamily = DataFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberDim, selectedLabelColor = Amber2)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Pre-record · ${uiState.transportName}".uppercase(),
                fontFamily = DataFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 2.2.sp,
                color = Text3
            )
            Text(
                text = "Channel Set".uppercase(),
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 40.sp,
                lineHeight = 40.sp,
                color = Text1
            )

            Spacer(Modifier.height(13.dp))

            // Rate budget meter
            NotchedPanel(
                modifier = Modifier.fillMaxWidth().border(1.dp, AmberLine, NotchShape(16.dp)),
                notchSize = 16.dp
            ) {
                Column(modifier = Modifier.padding(15.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        MetricReadout("Effective rate", "$hz", "Hz", valueSize = 32)
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "$enabledCount channels",
                                fontFamily = DataFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Text1
                            )
                            Text(
                                "~115 ms / sweep",
                                fontFamily = DataFontFamily,
                                fontSize = 10.5.sp,
                                color = Text3,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                    // Meter bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Surface4)
                            .border(1.dp, LineColor, RoundedCornerShape(5.dp))
                    ) {
                        val fill = enabledCount / 10f
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fill.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(Amber)
                        )
                    }
                    Row(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("!", color = Amber, fontSize = 13.sp)
                        Spacer(Modifier.width(7.dp))
                        Text(
                            "K-line is rate-limited — fewer channels = faster sampling.",
                            fontFamily = DataFontFamily,
                            fontSize = 10.5.sp,
                            color = Text2
                        )
                    }
                }
            }

            Spacer(Modifier.height(13.dp))

            // Preset selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Surface2)
                    .border(1.dp, LineColor, RoundedCornerShape(10.dp))
                    .padding(3.dp)
            ) {
                listOf(ChannelPreset.WOT_LIMP to "WOT / Limp", ChannelPreset.AMBIENT to "Ambient", ChannelPreset.CUSTOM to "Custom").forEach { (preset, label) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (uiState.preset == preset) Surface4 else Color.Transparent)
                            .clickable { viewModel.setPreset(preset) }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            fontFamily = DataFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.66.sp,
                            color = if (uiState.preset == preset) Text1 else Text3
                        )
                    }
                }
            }

            Spacer(Modifier.height(13.dp))

            // Priority channels section
            SectionLabel("Priority · limp-mode set")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Surface2,
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    uiState.channels.filter { it.priority }.forEach { ch ->
                        ChannelRow(ch, onToggle = { viewModel.toggleChannel(ch.hex) })
                    }
                }
            }

            Spacer(Modifier.height(13.dp))

            // Available channels section
            SectionLabel("Available · adds latency")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Surface2,
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    uiState.channels.filter { !it.priority }.forEach { ch ->
                        ChannelRow(ch, onToggle = { viewModel.toggleChannel(ch.hex) })
                    }
                }
            }

            Spacer(Modifier.height(100.dp))
        }

        // Start Recording button (floating at bottom)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            PrimaryButton(
                text = "Start Recording · $enabledCount ch @ $hz Hz",
                onClick = onStartRecording,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ChannelRow(
    channel: ChannelSetViewModel.ChannelItem,
    onToggle: () -> Unit
) {
    val color = pidColor(channel.pid)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            channel.hex,
            fontFamily = DataFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = Text3,
            modifier = Modifier.width(34.dp)
        )
        Box(
            modifier = Modifier
                .size(9.dp)
                .background(if (channel.enabled) color else Surface4, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                channel.pid.description,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                color = Text1
            )
            Text(
                "${channel.pid.unit} · ${subtitleFor(channel.pid)}",
                fontFamily = DataFontFamily,
                fontSize = 10.sp,
                color = Text3,
                modifier = Modifier.padding(top = 1.dp)
            )
        }
        // Toggle switch
        Box(
            modifier = Modifier
                .size(42.dp, 25.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (channel.enabled) Amber else Surface4)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .offset(
                        x = if (channel.enabled) 18.dp else 2.dp,
                        y = 2.5.dp
                    )
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
            )
        }
    }
    HorizontalDivider(color = LineColor)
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

private fun pidColor(pid: com.easyobd.model.Pid) = when (pid) {
    com.easyobd.model.Pid.RPM -> ChartRpm
    com.easyobd.model.Pid.CALCULATED_LOAD -> ChartThr
    com.easyobd.model.Pid.MAF -> ChartMaf
    com.easyobd.model.Pid.COOLANT_TEMP -> ChartClt
    com.easyobd.model.Pid.THROTTLE_POSITION -> ChartThr
    com.easyobd.model.Pid.TIMING_ADVANCE -> Amber2
    com.easyobd.model.Pid.INTAKE_AIR_TEMP -> ChartClt
    com.easyobd.model.Pid.LTFT_BANK1 -> StatusOk
    else -> Text3
}

private fun subtitleFor(pid: com.easyobd.model.Pid) = when (pid) {
    com.easyobd.model.Pid.RPM -> "reference"
    com.easyobd.model.Pid.CALCULATED_LOAD -> "load axis"
    com.easyobd.model.Pid.MAF -> "dropout vs expected"
    com.easyobd.model.Pid.COOLANT_TEMP -> "thermal trigger"
    com.easyobd.model.Pid.THROTTLE_POSITION -> "WOT event marker"
    com.easyobd.model.Pid.TIMING_ADVANCE -> "knock / retard"
    com.easyobd.model.Pid.INTAKE_AIR_TEMP -> "heat-soak context"
    com.easyobd.model.Pid.LTFT_BANK1 -> "closed-loop only"
    else -> ""
}
