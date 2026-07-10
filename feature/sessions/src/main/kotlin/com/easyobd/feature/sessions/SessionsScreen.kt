package com.easyobd.feature.sessions

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.easyobd.core.data.repository.RecordingManager
import com.easyobd.core.database.entity.SessionEntity
import com.easyobd.core.database.entity.VehicleEntity
import com.easyobd.core.designsystem.component.*
import com.easyobd.core.designsystem.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SessionsScreen(
    viewModel: SessionsViewModel = hiltViewModel(),
    onSessionSelected: (Long) -> Unit = {},
    onStartRecording: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessions by viewModel.filteredSessions.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Required Bluetooth permissions vary by Android version
    val requiredPermissions = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    fun hasBluetoothPermissions(): Boolean {
        return requiredPermissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    // Capture the connection logic so the permission callback can invoke it after grant
    val onRecordRequested = remember(uiState.selectedVehicleId, uiState.vehicles) {
        {
            val vehicleId = uiState.selectedVehicleId
                ?: uiState.vehicles.keys.firstOrNull() ?: return@remember
            val vehicle = uiState.vehicles[vehicleId]
            val channels = parseChannelSet(vehicle?.defaultChannelsJson)
                ?: setOf(
                    com.easyobd.model.Pid.RPM,
                    com.easyobd.model.Pid.COOLANT_TEMP,
                    com.easyobd.model.Pid.VEHICLE_SPEED,
                    com.easyobd.model.Pid.THROTTLE_POSITION
                )
            viewModel.startConnectAndRecord(
                adapterAddress = vehicle?.adapterAddress ?: "10.0.2.2:35000",
                vehicleId = vehicleId,
                channels = channels
            )
            onStartRecording()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val allGranted = grants.values.all { it }
        if (allGranted) {
            onRecordRequested()
        } else {
            Toast.makeText(context, "Bluetooth permission required to connect", Toast.LENGTH_SHORT).show()
            viewModel.logPermissionDenied()
        }
    }

    val pulseAlpha by rememberInfiniteTransition().animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // App bar: "N logged" eyebrow + "SESSIONS" title + search icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        "${sessions.size} logged".uppercase(),
                        fontFamily = DataFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        letterSpacing = 2.42.sp,
                        color = Text3
                    )
                    Text(
                        "Sessions",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 40.sp,
                        lineHeight = 40.sp,
                        color = Text1
                    )
                }
                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .size(38.dp)
                        .background(Surface2, RoundedCornerShape(9.dp))
                        .border(1.dp, LineColor, RoundedCornerShape(9.dp))
                ) {
                    Text("⌕", color = Text1, fontSize = 19.sp)
                }
            }

            // Recording banner
            AnimatedVisibility(visible = uiState.recordingPhase == RecordingManager.Phase.RECORDING) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = AmberDim,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp, 16.dp, 14.dp, 22.dp)
                            .border(1.dp, AmberLine, RoundedCornerShape(14.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .height(56.dp)
                                .background(
                                    Color(0xFFF6A31F),
                                    RoundedCornerShape(4.dp)
                                )
                                .drawBehind {
                                    // Hazard stripes
                                    for (i in 0..6) {
                                        drawLine(
                                            Color(0xFF0B0E12),
                                            Offset(0f, i * 10.dp.toPx()),
                                            Offset(size.width, (i + 4) * 10.dp.toPx()),
                                            strokeWidth = 3.dp.toPx()
                                        )
                                    }
                                }
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            TelltaleLabel("Recording", DotStatus.OK, color = Amber2)
                            Text(
                                text = formatElapsed(uiState.recordingElapsedMs),
                                fontFamily = DataFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 46.sp,
                                color = Text1
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${uiState.recordingSampleCount} smpl",
                                fontFamily = DataFontFamily,
                                fontSize = 11.sp,
                                color = Text2
                            )
                            Text(
                                "${uiState.vehicles.values.firstOrNull()?.name ?: ""}",
                                fontFamily = DataFontFamily,
                                fontSize = 11.sp,
                                color = Text2
                            )
                        }
                    }
                }
            }

            // Filter chips (scrollable, clipped to bounds)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Vehicle filter chip
                FilterChip(
                    selected = uiState.selectedVehicleId != null,
                    onClick = { viewModel.setSelectedVehicle(if (uiState.selectedVehicleId != null) null else 1L) },
                    label = {
                        Text(
                            uiState.vehicles[uiState.selectedVehicleId]?.name ?: "All vehicles",
                            fontFamily = DataFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmberDim,
                        selectedLabelColor = Amber2
                    )
                )
                FilterChip(
                    selected = false,
                    onClick = {},
                    label = { Text("DTCs", fontFamily = DataFontFamily, fontSize = 12.sp) },
                    leadingIcon = { StatusDot(DotStatus.ALARM, size = 6.dp) }
                )
                FilterChip(
                    selected = false,
                    onClick = {},
                    label = { Text("This month", fontFamily = DataFontFamily, fontSize = 12.sp) }
                )
                FilterChip(
                    selected = false,
                    onClick = {},
                    label = { Text("WOT only", fontFamily = DataFontFamily, fontSize = 12.sp) }
                )
            }

            // Session list grouped by recency
            if (sessions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No sessions yet", style = MaterialTheme.typography.headlineMedium, color = Text2)
                        Spacer(Modifier.height(8.dp))
                        Text("Tap Record to start", style = MaterialTheme.typography.bodyMedium, color = Text3)
                    }
                }
            } else {
                val groupedSessions = remember(sessions) { groupByRecency(sessions) }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    groupedSessions.forEach { (label, group) ->
                        item {
                            Text(
                                text = label.uppercase(),
                                fontFamily = DataFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                letterSpacing = 2.2.sp,
                                color = Text3,
                                modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp)
                            )
                        }
                        items(group) { item ->
                            SessionCard(
                                session = item.session,
                                vehicle = item.vehicle,
                                sparkline = uiState.sparklineMap[item.session.id],
                                onClick = { onSessionSelected(item.session.id) }
                            )
                        }
                    }
                }
            }
        }

        // Record FAB (spec: notched amber with pulsing dot)
        if (uiState.recordingPhase != RecordingManager.Phase.RECORDING) {
            Button(
                onClick = {
                    if (hasBluetoothPermissions()) {
                        onRecordRequested()
                    } else {
                        permissionLauncher.launch(requiredPermissions)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 100.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = OnAmber),
                shape = NotchShape(13.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .background(OnAmber, RoundedCornerShape(50))
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Record",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    letterSpacing = 0.84.sp,
                    color = OnAmber
                )
            }
        }
    }
}

@Composable
private fun SessionCard(
    session: SessionEntity,
    vehicle: VehicleEntity?,
    sparkline: List<Float>?,
    onClick: () -> Unit
) {
    NotchedPanel(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        notchSize = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp, 14.dp)
        ) {
            // Row 1: vehicle badge + name + time
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (vehicle != null) {
                    Text(
                        text = vehicle.name.take(4).uppercase(),
                        fontFamily = DataFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.6.sp,
                        color = Text2,
                        modifier = Modifier
                            .background(Surface3, RoundedCornerShape(6.dp))
                            .border(1.dp, LineColor2, RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                }
                Text(
                    text = session.label.ifBlank { "Session #${session.id}" },
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Text1,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = relativeTime(session.startedAt),
                    fontFamily = DataFontFamily,
                    fontSize = 11.sp,
                    color = Text3
                )
            }

            // Row 2: sparkline
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .background(Surface1, RoundedCornerShape(6.dp))
                    .drawBehind {
                        val data = sparkline
                        if (data != null && data.size >= 2) {
                            val min = data.min()
                            val max = data.max()
                            val range = (max - min).coerceAtLeast(1f)
                            val path = Path()
                            data.forEachIndexed { i, v ->
                                val x = size.width * i / (data.size - 1)
                                val y = size.height * (1f - (v - min) / range)
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, ChartRpm, style = Stroke(width = 2.dp.toPx()))
                        }
                    }
            )

            // Row 3: meta + status pills
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val durationMs = (session.endedAt ?: session.startedAt) - session.startedAt
                Text(
                    text = "${formatTimestamp(session.startedAt)} · ${formatElapsed(durationMs)} · ${session.sampleCount} smpl",
                    fontFamily = DataFontFamily,
                    fontSize = 11.sp,
                    color = Text3,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill("Healthy", DotStatus.OK)
                }
            }
        }
    }
}

// ═══════════════════════════════════════════
//  Helpers
// ═══════════════════════════════════════════

private fun groupByRecency(sessions: List<SessionsViewModel.SessionWithVehicle>): List<Pair<String, List<SessionsViewModel.SessionWithVehicle>>> {
    val now = System.currentTimeMillis()
    val dayMs = 24L * 60 * 60 * 1000
    val weekMs = 7L * dayMs

    val today = mutableListOf<SessionsViewModel.SessionWithVehicle>()
    val thisWeek = mutableListOf<SessionsViewModel.SessionWithVehicle>()
    val earlier = mutableListOf<SessionsViewModel.SessionWithVehicle>()

    sessions.forEach { item ->
        val age = now - item.session.startedAt
        when {
            age < dayMs -> today.add(item)
            age < weekMs -> thisWeek.add(item)
            else -> earlier.add(item)
        }
    }

    return listOfNotNull(
        if (today.isNotEmpty()) "Today" to today else null,
        if (thisWeek.isNotEmpty()) "This week" to thisWeek else null,
        if (earlier.isNotEmpty()) "Earlier" to earlier else null
    )
}

private fun relativeTime(timestampMs: Long): String {
    val diff = System.currentTimeMillis() - timestampMs
    val minutes = diff / 60_000
    val hours = diff / 3_600_000
    val days = diff / 86_400_000
    return when {
        minutes < 1 -> "Now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> formatTimestamp(timestampMs)
    }
}

private fun formatElapsed(ms: Long): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%d:%02d".format(min, sec)
}

private fun formatTimestamp(ms: Long): String =
    SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(ms))

/** Parse defaultChannelsJson (comma-separated PID names) into a Set<Pid>. Returns null if json is null/empty. */
private fun parseChannelSet(json: String?): Set<com.easyobd.model.Pid>? {
    if (json.isNullOrBlank()) return null
    return try {
        json.trim('[', ']', '"', ' ')
            .split(",")
            .mapNotNull { name ->
                try { com.easyobd.model.Pid.valueOf(name.trim()) } catch (_: Exception) { null }
            }
            .toSet()
            .ifEmpty { null }
    } catch (_: Exception) {
        null
    }
}
