package com.easyobd.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easyobd.core.designsystem.theme.DataFontFamily
import com.easyobd.core.designsystem.theme.DisplayFontFamily
import com.easyobd.core.designsystem.theme.Text1
import com.easyobd.core.designsystem.theme.Text3

/**
 * Doorway card — notched panel with telltale header, icon area, title + subtitle.
 * CSS: .door pattern used 4× in Session Detail.
 */
@Composable
fun DoorwayCard(
    title: String,
    subtitle: String,
    telltaleLabel: String,
    telltaleColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Pair<String, DotStatus>? = null,
    icon: @Composable () -> Unit
) {
    NotchedPanel(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 118.dp),
        notchSize = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onClick() }
                .padding(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TelltaleLabel(
                    text = telltaleLabel,
                    status = DotStatus.OFF,
                    color = telltaleColor
                )
                if (badge != null) {
                    StatusPill(badge.first, badge.second)
                }
            }

            // Icon area (sparkline / symbol)
            Box(modifier = Modifier.weight(1f)) {
                icon()
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = title,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                letterSpacing = (-0.16).sp,
                color = Text1
            )
            Text(
                text = subtitle,
                fontFamily = DataFontFamily,
                fontSize = 10.5.sp,
                color = Text3,
                modifier = Modifier.padding(top = 3.dp)
            )
        }
    }
}


