package com.easyobd.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easyobd.core.designsystem.theme.*

/**
 * Angular toggle chip — sharp-corner chip with color swatch square + label.
 * CSS: .tog / .tog.on
 * Used for chart channel toggles and bottom toolbar.
 */
@Composable
fun AngularToggle(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    swatchColor: Color = Text3,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val bg = if (selected) Surface3 else Surface2
    val borderColor = if (selected) LineColor2 else LineColor
    val textColor = if (selected) Text1 else Text2

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            } else {
                // Default swatch square
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (selected) swatchColor else Surface4)
                )
            }
            Text(
                text = label,
                fontFamily = DataFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = 0.48.sp,
                color = textColor
            )
        }
    }
}

/**
 * Angular toggle row — horizontal scrollable row of AngularToggle chips.
 * CSS: .chip-row equivalent for angular toggles.
 */
@Composable
fun AngularToggleRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}
