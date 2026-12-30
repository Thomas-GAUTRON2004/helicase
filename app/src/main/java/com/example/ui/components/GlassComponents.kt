package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AbyssBackground
import com.example.ui.theme.LabBorder
import com.example.ui.theme.LabSurface

/**
 * Clean matte charcoal backdrop matching the calm, high-contrast reference screenshot.
 */
@Composable
fun AuroraLabBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AbyssBackground),
        content = content
    )
}

/**
 * Clean matte graphite surface panel with crisp subtle border (no noisy glass glare).
 */
fun Modifier.glassPanel(
    shape: Shape = RoundedCornerShape(20.dp),
    accent: Color? = null,
    fillAlpha: Float = 1f,
    borderWidth: Dp = 1.dp
): Modifier {
    val bg = LabSurface.copy(alpha = fillAlpha)
    val borderColor = accent?.copy(alpha = 0.65f) ?: LabBorder
    return this
        .clip(shape)
        .background(bg)
        .border(width = borderWidth, color = borderColor, shape = shape)
}
