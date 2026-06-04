package com.easyobd.feature.recording

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.easyobd.core.data.repository.RecordingManager
import com.easyobd.core.designsystem.component.*
import com.easyobd.core.designsystem.theme.*

@Composable
fun RecordingScreen(
    viewModel: RecordingViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onStop: (sessionId: Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val pulseAlpha by rememberInfiniteTransition().animateFloat(
        1f, 0.32f, infiniteRepeatable(tween(1400), RepeatMode.Reverse)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp, 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Text("←", color = Text1, fontSize = 20.sp)
            }
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = uiState.vehicleName.ifBlank { "Vehicle" }.uppercase(),
                    fontFamily = DataFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 2.2.sp,
                    color = Text3
                )
                Text(
                    text = "Recording".uppercase(),
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = Text1
                )
            }
            Spacer(Modifier.weight(1f))
            TelltaleLabel(
                text = "38ms",
                status = DotStatus.OK,
                color = StatusOk
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // Hazard-stripe recording banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AmberDim,
                shape = RoundedCornerShape(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(0.dp)
                        .border(1.dp, AmberLine, RoundedCornerShape(14.dp))
                        .drawBehind {
                            // Left hazard stripe
                            for (i in 0..6) {
                                drawLine(
                                    Amber,
                                    Offset(0f, i * 10.dp.toPx()),
                                    Offset(8.dp.toPx(), (i + 4) * 10.dp.toPx()),
                                    strokeWidth = 2.dp.toPx()
                                )
                                drawLine(
                                    Surface0,
                                    Offset(0f, (i + 1) * 10.dp.toPx()),
                                    Offset(8.dp.toPx(), (i + 5) * 10.dp.toPx()),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp, 16.dp, 16.dp, 22.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                TelltaleLabel(
                                    "Recording",
                                    DotStatus.OK,
                                    color = Amber2,
                                )
                                Text(
                                    text = formatElapsed(uiState.elapsedMs),
                                    fontFamily = DataFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 46.sp,
                                    lineHeight = 46.sp,
                                    color = Text1,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "VEI-327 · BT",
                                    fontFamily = DataFontFamily,
                                    fontSize = 11.sp,
                                    color = Text3
                                )
                                Text(
                                    "4 channels",
                                    fontFamily = DataFontFamily,
                                    fontSize = 11.sp,
                                    color = Text2,
                                    modifier = Modifier.padding(top = 3.dp)
                                )
                                Text(
                                    "${uiState.sampleCount} smpl · 8.7Hz",
                                    fontFamily = DataFontFamily,
                                    fontSize = 11.sp,
                                    color = Text2,
                                    modifier = Modifier.padding(top = 3.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("✓", color = StatusOk, fontSize = 13.sp)
                            Spacer(Modifier.width(7.dp))
                            Text(
                                "Writing to disk · 0 dropped frames",
                                fontFamily = DataFontFamily,
                                fontSize = 10.5.sp,
                                color = StatusOk
                            )
                        }
                    }
                }
            }

            // Live metric tiles (2×2 grid)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiveTile("RPM", "4,820", color = ChartRpm, modifier = Modifier.weight(1f))
                LiveTile("Throttle", "100%", color = ChartThr, modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiveTile("Coolant", "104°C", color = StatusWarn, status = DotStatus.WARN, modifier = Modifier.weight(1f))
                LiveTile("Speed", "112 km/h", color = ChartSpd, modifier = Modifier.weight(1f))
            }

            // Live sparkline trace
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Surface2,
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(11.dp, 13.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TelltaleLabel("LIVE · RPM", DotStatus.OFF, color = Text3)
                        Text(
                            "last 30s",
                            fontFamily = DataFontFamily,
                            fontSize = 10.sp,
                            color = Text3
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .drawBehind {
                                val pts = listOf(
                                    0f to 0.85f, 0.08f to 0.78f, 0.16f to 0.82f,
                                    0.25f to 0.53f, 0.33f to 0.58f, 0.42f to 0.32f,
                                    0.5f to 0.37f, 0.58f to 0.18f, 0.67f to 0.21f,
                                    0.75f to 0.11f, 0.83f to 0.16f, 0.92f to 0.09f, 1f to 0.12f
                                )
                                val path = Path().apply {
                                    moveTo(0f, size.height * pts[0].second)
                                    pts.drop(1).forEach { (x, y) ->
                                        lineTo(size.width * x, size.height * y)
                                    }
                                }
                                drawPath(path, ChartRpm, style = Stroke(width = 2.dp.toPx()))
                                // End dot
                                val last = pts.last()
                                drawCircle(
                                    ChartRpm,
                                    radius = 3.5.dp.toPx(),
                                    center = Offset(size.width * last.first, size.height * last.second)
                                )
                            }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Stop & Save button
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = StatusAlarm,
                shape = NotchShape(18.dp),
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = {
                        viewModel.stopRecording()
                        onStop(uiState.sessionId)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    ),
                    shape = NotchShape(18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(Color.White, RoundedCornerShape(3.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Stop & Save",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        letterSpacing = 1.36.sp
                    )
                }
            }
            Text(
                "Also stoppable from the notification shade",
                fontFamily = DataFontFamily,
                fontSize = 10.sp,
                color = Text3,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun LiveTile(
    label: String,
    value: String,
    color: Color,
    status: DotStatus = DotStatus.OFF,
    modifier: Modifier = Modifier
) {
    NotchedPanel(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Spec: series-color dot (circle, not square)
                if (status != DotStatus.OFF) StatusDot(status, size = 8.dp)
                else Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(color, RoundedCornerShape(50))
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    label.uppercase(),
                    fontFamily = DataFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    color = Text3
                )
            }
            Text(
                value,
                fontFamily = DataFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                lineHeight = 36.sp,
                color = color,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

private fun formatElapsed(ms: Long): String {
    val h = ms / 3_600_000
    val m = (ms % 3_600_000) / 60_000
    val s = (ms % 60_000) / 1000
    return "%02d:%02d:%02d".format(h, m, s)
}
