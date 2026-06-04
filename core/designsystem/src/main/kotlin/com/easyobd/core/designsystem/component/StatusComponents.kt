package com.easyobd.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easyobd.core.designsystem.theme.*

// ═══════════════════════════════════════════
//  StatusDot — glowing telltale indicator
// ═══════════════════════════════════════════

enum class DotStatus { OK, WARN, ALARM, OFF }

@Composable
fun StatusDot(
    status: DotStatus,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp
) {
    val (color, dimColor) = when (status) {
        DotStatus.OK -> StatusOk to StatusOkDim
        DotStatus.WARN -> StatusWarn to StatusWarnDim
        DotStatus.ALARM -> StatusAlarm to StatusAlarmDim
        DotStatus.OFF -> Text3 to Color.Transparent
    }
    val glowColor = when (status) {
        DotStatus.OFF -> Text3
        else -> color
    }
    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                // Soft glow behind the dot
                if (status != DotStatus.OFF) {
                    drawCircle(glowColor, radius = size.toPx() * 1.5f, alpha = 0.25f)
                }
            }
            .background(color, CircleShape)
    )
}

// ═══════════════════════════════════════════
//  StatusPill — mono label + dot
// ═══════════════════════════════════════════

@Composable
fun StatusPill(
    text: String,
    status: DotStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        DotStatus.OK -> StatusOkDim to StatusOk
        DotStatus.WARN -> StatusWarnDim to StatusWarn
        DotStatus.ALARM -> StatusAlarmDim to StatusAlarm
        DotStatus.OFF -> Surface4 to Text2
    }
    Row(
        modifier = modifier
            .background(bg, RoundedCornerShape(6.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        StatusDot(status = status)
        Text(
            text = text.uppercase(),
            fontFamily = DataFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.66.sp,
            color = fg
        )
    }
}

// ═══════════════════════════════════════════
//  TelltaleLabel — uppercase mono + dot
// ═══════════════════════════════════════════

@Composable
fun TelltaleLabel(
    text: String,
    status: DotStatus = DotStatus.OFF,
    modifier: Modifier = Modifier,
    color: Color = Text1
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatusDot(status = status)
        Text(
            text = text.uppercase(),
            fontFamily = DataFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            letterSpacing = 0.96.sp,
            color = color
        )
    }
}

// ═══════════════════════════════════════════
//  MetricReadout — tabular value + unit + label
// ═══════════════════════════════════════════

@Composable
fun MetricReadout(
    label: String,
    value: String,
    unit: String = "",
    modifier: Modifier = Modifier,
    valueColor: Color = Text1,
    valueSize: Int = 30,
    unitSize: Int = 13,
    subtitle: String? = null
) {
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            fontFamily = DataFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp,
            letterSpacing = 1.47.sp,
            color = Text3
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                fontFamily = DataFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = valueSize.sp,
                lineHeight = valueSize.sp,
                letterSpacing = (-0.3).sp,
                color = valueColor
            )
            if (unit.isNotEmpty()) {
                Text(
                    text = unit,
                    fontFamily = DataFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = unitSize.sp,
                    color = Text2,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontFamily = DataFontFamily,
                fontSize = 11.sp,
                color = Text3,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
