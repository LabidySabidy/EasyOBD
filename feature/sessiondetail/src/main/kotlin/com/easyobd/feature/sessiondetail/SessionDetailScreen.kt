package com.easyobd.feature.sessiondetail

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.easyobd.core.database.entity.SessionEntity
import com.easyobd.core.designsystem.component.*
import com.easyobd.core.designsystem.theme.*
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.*

// Re-export DoorwayCard usage note: shared component from designsystem

@Composable
fun SessionDetailScreen(
    sessionId: Long,
    onBack: () -> Unit = {},
    onChartExplorer: () -> Unit = {},
    onDtc: () -> Unit = {},
    onCompare: (compareSessionId: Long) -> Unit = {},
    viewModel: SessionDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(sessionId) { viewModel.loadSession(sessionId) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        uri?.let { viewModel.exportCsv(it) }
    }

    val session = uiState.session
    var showCompareDialog by remember { mutableStateOf(false) }

    if (session == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Amber)
        }
        return
    }

    val peakRpm = remember(uiState.pidStats) {
        uiState.pidStats
            .filter { it.pid == "RPM" }
            .map { it.max_val }
            .maxOrNull()
            ?.let { (it / 1000).toInt() }
    }

    val distanceStr = session.distanceMeters?.let { "%.1f".format(it / 1000.0) }
    val durStr = viewModel.formatDuration(session.startedAt, session.endedAt)

    Column(modifier = Modifier.fillMaxSize()) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp, 12.dp, 14.dp, 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Text("←", color = Text1, fontSize = 20.sp)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { /* overflow menu */ }) {
                Text("⋯", color = Text1, fontSize = 24.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // Eyebrow + title
            Text(
                "${uiState.vehicle?.let { "${it.year} ${it.make}" } ?: ""} · ${uiState.vehicle?.name ?: ""}".uppercase(),
                fontFamily = DataFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 2.2.sp,
                color = Text3
            )
            Text(
                session.label.ifBlank { "Session #${session.id}" }.uppercase(),
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 40.sp,
                lineHeight = 40.sp,
                color = Text1
            )
            Text(
                formatFullTimestamp(session.startedAt),
                fontFamily = DataFontFamily,
                fontSize = 13.sp,
                color = Text2,
                modifier = Modifier.padding(top = 5.dp)
            )

            // Headline stats grid (4 cols)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Surface2,
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(15.dp, 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MetricReadout("Dur", durStr, valueSize = 19)
                    MetricReadout("Dist", distanceStr ?: "—", unit = if (distanceStr != null) "km" else "", valueSize = 19)
                    MetricReadout("Smpl", "${session.sampleCount}", valueSize = 19)
                    MetricReadout("Pk rpm", peakRpm?.toString() ?: "—", unit = if (peakRpm != null) "k" else "", valueSize = 19)
                }
            }

            // Health verdict strip
            NotchedPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AmberLine, NotchShape(16.dp)),
                notchSize = 16.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusDot(DotStatus.WARN, size = 11.dp)
                        Spacer(Modifier.width(11.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "1 Area of attention",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 0.15.sp,
                                color = Text1
                            )
                            Text(
                                "MAF actual fell 38% below expected under sustained WOT",
                                fontFamily = DataFontFamily,
                                fontSize = 11.sp,
                                color = Text2,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        Text("→", color = Text3, fontSize = 18.sp)
                    }
                    Row(
                        modifier = Modifier.padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        StatusPill("Coolant", DotStatus.OK)
                        StatusPill("Fuel trim", DotStatus.OK)
                        StatusPill("MAF", DotStatus.WARN)
                        if (uiState.dtcs.isNotEmpty()) StatusPill("${uiState.dtcs.size} DTC", DotStatus.ALARM)
                    }
                }
            }

            // Explore section
            SectionLabel("Explore")

            // 2×2 doorway cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DoorwayCard(
                    title = "Chart Explorer",
                    subtitle = "${uiState.channelSet.size} channels · synced",
                    telltaleLabel = "CHARTS",
                    telltaleColor = Amber2,
                    onClick = onChartExplorer,
                    modifier = Modifier.weight(1f),
                    icon = {
                        // Mini sparkline
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .drawBehind {
                                    val path = Path().apply {
                                        moveTo(0f, size.height * .87f)
                                        lineTo(size.width * .25f, size.height * .67f)
                                        lineTo(size.width * .5f, size.height * .73f)
                                        lineTo(size.width * .75f, size.height * .3f)
                                        lineTo(size.width * .85f, size.height * .17f)
                                        lineTo(size.width * 1f, size.height * .53f)
                                    }
                                    drawPath(path, ChartRpm, style = Stroke(width = 2.dp.toPx()))
                                }
                        )
                    }
                )
                DoorwayCard(
                    title = "DTC & Freeze",
                    subtitle = "P0171 · P1101",
                    telltaleLabel = "DIAGNOSTICS",
                    telltaleColor = StatusAlarm,
                    badge = if (uiState.dtcs.isNotEmpty()) "2" to DotStatus.ALARM else null,
                    onClick = onDtc,
                    modifier = Modifier.weight(1f),
                    icon = {
                        Text("⚠", fontSize = 30.sp, modifier = Modifier.padding(top = 6.dp, bottom = 4.dp))
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DoorwayCard(
                    title = "Overlay run",
                    subtitle = "vs. healthy pull",
                    telltaleLabel = "COMPARE",
                    telltaleColor = ChartClt,
                    onClick = {
                        if (uiState.otherSessions.isEmpty()) onCompare(-1)
                        else showCompareDialog = true
                    },
                    modifier = Modifier.weight(1f),
                    icon = {
                        Text("⇌", fontSize = 30.sp, modifier = Modifier.padding(top = 6.dp, bottom = 4.dp))
                    }
                )
                DoorwayCard(
                    title = "Export CSV",
                    subtitle = "${session.sampleCount} rows · ${uiState.channelSet.size} ch",
                    telltaleLabel = "EXPORT",
                    telltaleColor = Text2,
                    onClick = {
                        csvLauncher.launch("session_${session.id}.csv")
                    },
                    modifier = Modifier.weight(1f),
                    icon = {
                        Text("↓", fontSize = 30.sp, modifier = Modifier.padding(top = 6.dp, bottom = 4.dp))
                    }
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }

    // Compare session picker dialog
    if (showCompareDialog) {
        AlertDialog(
            onDismissRequest = { showCompareDialog = false },
            title = { Text("Compare with…", color = Text1) },
            text = {
                Column {
                    uiState.otherSessions.forEach { s ->
                        TextButton(
                            onClick = { showCompareDialog = false; onCompare(s.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(s.label.ifBlank { "Session #${s.id}" }, color = Text1)
                                Text("${s.sampleCount} samples · ${SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(s.startedAt))}", fontFamily = DataFontFamily, fontSize = 11.sp, color = Text3)
                            }
                        }
                    }
                    if (uiState.otherSessions.isEmpty()) {
                        Text("No other sessions to compare", color = Text3)
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showCompareDialog = false }) { Text("Cancel") } }
        )
    }
}



private fun formatFullTimestamp(ms: Long): String =
    SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault()).format(Date(ms))

/** Helper for compare dialog */
private fun formatTimestamp(ms: Long): String =
    SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(ms))
