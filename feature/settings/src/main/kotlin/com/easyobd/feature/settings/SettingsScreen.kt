package com.easyobd.feature.settings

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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.easyobd.core.database.entity.ThresholdRuleEntity
import com.easyobd.core.designsystem.component.*
import com.easyobd.core.designsystem.theme.*
import com.easyobd.model.OperatingState
import com.easyobd.model.Pid

@Composable
fun SettingsScreen(onRules: () -> Unit = {}, viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // App bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(22.dp, 20.dp, 18.dp, 10.dp)
        ) {
            Text(
                "Settings".uppercase(),
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 40.sp,
                lineHeight = 40.sp,
                color = Text1
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // ── Adapter status hero ──
            NotchedPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StatusOkDim, NotchShape(16.dp)),
                notchSize = 16.dp
            ) {
                Row(
                    modifier = Modifier.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(StatusOkDim),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⚡", fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(13.dp))
                    Column {
                        Text(
                            "VEI-327 Adapter",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Text1
                        )
                        TelltaleLabel(
                            "Connected · 38ms · ISO 9141-2",
                            DotStatus.OK,
                            color = StatusOk
                        )
                    }
                }
            }

            // ── Connection & Dongle ──
            SectionLabel("Connection & dongle")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Surface2,
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    SettingsRow("Paired adapters", "VEI-327 · 1 saved", showChevron = true, icon = "⚡")
                    HorizontalDivider(color = LineColor, modifier = Modifier.padding(horizontal = 14.dp))
                    SettingsRow("Auto-connect on launch", "Reconnect last adapter", showToggle = true, toggleOn = true, icon = "↻")
                    HorizontalDivider(color = LineColor, modifier = Modifier.padding(horizontal = 14.dp))
                    SettingsRow("Protocol / PID profile", "Per-car · force ISO 9141-2", showChevron = true, icon = "☰")
                }
            }

            // ── Data & Export ──
            SectionLabel("Data & export")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Surface2,
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    SettingsRow("CSV export defaults", "All channels · raw resolution", showChevron = true, icon = "↓")
                    HorizontalDivider(color = LineColor, modifier = Modifier.padding(horizontal = 14.dp))
                    SettingsRow("Storage", "62 sessions · 184 MB", showChevron = true, icon = "◈")
                }
            }

            // ── Appearance ──
            SectionLabel("Appearance")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Surface2,
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    // Units segmented control
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(13.dp, 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Units",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = Text1,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Surface2)
                                .border(1.dp, LineColor, RoundedCornerShape(8.dp))
                                .padding(2.dp)
                        ) {
                            listOf("Metric" to true, "Imperial" to false).forEach { (label, on) ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (on) Surface4 else Color.Transparent)
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) {
                                    Text(label, fontFamily = DataFontFamily, fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp, color = if (on) Text1 else Text3)
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = LineColor, modifier = Modifier.padding(horizontal = 14.dp))
                    SettingsRow("Dynamic color", "Use wallpaper accent", showToggle = true, toggleOn = false)
                }
            }

            // ── Rule Editor ──
            SectionLabel("Rule Editor")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Surface2,
                shape = RoundedCornerShape(12.dp)
            ) {
                SettingsRow(
                    "Rule Editor",
                    "${uiState.rules.size} rules · per-vehicle thresholds",
                    showChevron = true,
                    icon = "⊞",
                    onClick = onRules
                )
            }

            // Build info
            Text(
                "EasyOBD · v1.0 · build 142",
                fontFamily = DataFontFamily,
                fontSize = 10.5.sp,
                color = Text3,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 90.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    showChevron: Boolean = false,
    showToggle: Boolean = false,
    toggleOn: Boolean = true,
    icon: String = "·",
    onClick: () -> Unit = {}
) {
    var toggled by remember { mutableStateOf(toggleOn) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = showChevron, onClick = onClick)
            .padding(13.dp, 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Surface3),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, color = Text2, fontSize = 18.sp)
        }
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontFamily = DisplayFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = Text1)
            Text(subtitle, fontFamily = DataFontFamily, fontSize = 10.5.sp, color = Text3, modifier = Modifier.padding(top = 2.dp))
        }
        if (showToggle) {
            Switch(checked = toggled, onCheckedChange = { toggled = it }, colors = SwitchDefaults.colors(checkedTrackColor = Amber))
        }
        if (showChevron) {
            Text("→", color = Text3, fontSize = 18.sp)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text.uppercase(),
            fontFamily = DataFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            letterSpacing = 2.2.sp,
            color = Text3
        )
        Spacer(Modifier.weight(1f))
        Box(Modifier.height(1.dp).fillMaxWidth(0.3f).background(LineColor))
    }
}

