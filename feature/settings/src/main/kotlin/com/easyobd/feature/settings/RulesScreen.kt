package com.easyobd.feature.settings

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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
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
fun RulesScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // App bar
        Column(modifier = Modifier.padding(start = 22.dp, end = 18.dp, top = 20.dp, bottom = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Text("←", color = Text1, fontSize = 20.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.vehicles.forEach { (id, name) ->
                        FilterChip(
                            selected = id == uiState.selectedVehicleId,
                            onClick = { viewModel.selectVehicle(id) },
                            label = { Text(name, fontFamily = DataFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberDim, selectedLabelColor = Amber2
                            )
                        )
                    }
                }
            }
            Text(
                "Per-vehicle thresholds".uppercase(),
                fontFamily = DataFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 2.2.sp,
                color = Text3,
                modifier = Modifier.padding(top = 12.dp)
            )
            Text(
                "Rule Editor",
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
            uiState.rules.forEach { rule ->
                val pid = try { Pid.valueOf(rule.pid) } catch (_: Exception) { null }
                RuleCard(rule, pid, onToggle = { viewModel.toggleRule(rule.id) })
            }

            OutlinedButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Amber2),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(AmberLine)
                )
            ) {
                Text("+ Add Rule", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Spacer(Modifier.height(40.dp))
        }
    }

    if (showAddDialog) {
        AddRuleDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { pid -> viewModel.addDefaultRule(pid); showAddDialog = false }
        )
    }
}

@Composable
internal fun RuleCard(
    rule: ThresholdRuleEntity,
    pid: Pid?,
    onToggle: () -> Unit
) {
    val greenLow = rule.greenLow.toFloat()
    val greenHigh = rule.greenHigh.toFloat()
    val yellowLow = rule.yellowLow.toFloat()
    val yellowHigh = rule.yellowHigh.toFloat()
    val redLow = rule.redLow.toFloat()
    val redHigh = rule.redHigh.toFloat()

    val totalRange = redHigh - redLow
    val redL = if (totalRange > 0) ((greenLow - redLow) / totalRange) * 100f else 18f
    val warnL = if (totalRange > 0) ((yellowLow - greenLow) / totalRange) * 100f else 14f
    val greenW = if (totalRange > 0) ((greenHigh - greenLow) / totalRange) * 100f else 36f
    val warnR = if (totalRange > 0) ((yellowHigh - greenHigh) / totalRange) * 100f else 14f
    val redR = if (totalRange > 0) ((redHigh - yellowHigh) / totalRange) * 100f else 18f

    NotchedPanel(
        modifier = Modifier.fillMaxWidth().then(if (!rule.enabled) Modifier.alpha(0.62f) else Modifier),
        notchSize = 16.dp
    ) {
        Column(modifier = Modifier.padding(15.dp, 15.dp, 15.dp, 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            pid?.description ?: rule.pid,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Text1
                        )
                        Spacer(Modifier.width(8.dp))
                        val os = try { OperatingState.valueOf(rule.operatingState) } catch (_: Exception) { OperatingState.WARM }
                        Text(
                            os.name,
                            fontFamily = DataFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.95.sp,
                            color = Amber2,
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(AmberDim)
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        "PID 0x${rule.pid} · ${pid?.unit ?: ""}",
                        fontFamily = DataFontFamily,
                        fontSize = 10.5.sp,
                        color = Text3,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
                Switch(
                    checked = rule.enabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(checkedTrackColor = Amber)
                )
            }

            if (rule.enabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .border(1.dp, LineColor2, RoundedCornerShape(5.dp))
                ) {
                    if (redL > 0) Box(Modifier.weight(redL).fillMaxHeight().background(StatusAlarm))
                    if (warnL > 0) Box(Modifier.weight(warnL).fillMaxHeight().background(StatusWarn))
                    if (greenW > 0) Box(Modifier.weight(greenW).fillMaxHeight().background(StatusOk))
                    if (warnR > 0) Box(Modifier.weight(warnR).fillMaxHeight().background(StatusWarn))
                    if (redR > 0) Box(Modifier.weight(redR).fillMaxHeight().background(StatusAlarm))
                }
                Row(modifier = Modifier.fillMaxWidth().padding(top = 3.dp)) {
                    Text("${"%.0f".format(greenLow)}", fontFamily = DataFontFamily, fontSize = 9.5.sp, color = Text3, modifier = Modifier.weight(redL * 0.01f))
                    Text("${"%.0f".format(greenHigh)}", fontFamily = DataFontFamily, fontSize = 9.5.sp, color = Text3, modifier = Modifier.weight((warnL + greenW + warnR) * 0.01f))
                    Text("${"%.0f".format(redHigh)}", fontFamily = DataFontFamily, fontSize = 9.5.sp, color = Text3, modifier = Modifier.weight(redR * 0.01f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                }
                val explanation = rule.explanationHigh
                if (explanation != null) {
                    Text(
                        explanation,
                        fontFamily = DataFontFamily,
                        fontSize = 10.5.sp,
                        color = Text2,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun AddRuleDialog(onDismiss: () -> Unit, onAdd: (Pid) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Rule", color = Text1) },
        text = {
            Column {
                Pid.entries.filter { it != Pid.OBD_STANDARD }.forEach { pid ->
                    TextButton(onClick = { onAdd(pid) }) {
                        Text("${pid.description} (${pid.unit})")
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
