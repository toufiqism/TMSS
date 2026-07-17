package com.banglatrac.tmss.presentation.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Compass-mark badge from the redesign mock: a rounded-square badge with a circle+tick glyph
 * (viewBox 24x24: circle r=8 centered, diagonal tick from (17,7) to (20,4)), drawn directly
 * rather than shipped as a raster asset so it can be recolored per context (dark badge on
 * light screens, translucent badge on the drawer's gradient header).
 */
@Composable
fun TmsLogoMark(
    badgeColor: Color,
    glyphColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    cornerRadius: Dp = 9.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .background(badgeColor, androidx.compose.foundation.shape.RoundedCornerShape(cornerRadius))
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val scale = this.size.width / 24f
            val strokeWidth = 2f * scale
            drawCircle(
                color = glyphColor,
                radius = 8f * scale,
                center = Offset(12f * scale, 12f * scale),
                style = Stroke(width = strokeWidth)
            )
            drawLine(
                color = glyphColor,
                start = Offset(17f * scale, 7f * scale),
                end = Offset(20f * scale, 4f * scale),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}
