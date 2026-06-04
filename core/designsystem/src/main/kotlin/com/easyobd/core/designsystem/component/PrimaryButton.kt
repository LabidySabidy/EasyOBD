package com.easyobd.core.designsystem.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easyobd.core.designsystem.theme.Amber
import com.easyobd.core.designsystem.theme.Amber2
import com.easyobd.core.designsystem.theme.DisplayFontFamily
import com.easyobd.core.designsystem.theme.OnAmber

/**
 * Primary button — amber gradient approximated (Amber2→Amber solid fill),
 * lifted shadow, white inset highlight (via border).
 * CSS: .btn.btn-primary
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = Amber,
            contentColor = OnAmber,
            disabledContainerColor = Amber.copy(alpha = 0.4f),
            disabledContentColor = OnAmber.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 6.dp,
            pressedElevation = 2.dp
        )
    ) {
        Text(
            text = text.uppercase(),
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            letterSpacing = 0.3.sp,
            color = OnAmber,
            modifier = Modifier.padding(vertical = 2.dp)
        )
    }
}

/**
 * Ghost / outline button — dark surface, light border.
 * CSS: .btn.btn-ghost
 */
@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = com.easyobd.core.designsystem.theme.Text1,
    borderColor: Color = com.easyobd.core.designsystem.theme.LineColor2
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = com.easyobd.core.designsystem.theme.Surface2,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Text(
            text = text.uppercase(),
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            letterSpacing = 0.3.sp,
            modifier = Modifier.padding(vertical = 2.dp)
        )
    }
}
