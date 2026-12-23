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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalNotebookPalette

/**
 * Draws a realistic ruled notebook page with subtle margin line, paper spine shadow,
 * and binding rings on the spine side (right side in Arabic RTL layout).
 */
@Composable
fun NotebookPagePaper(
    modifier: Modifier = Modifier,
    showRuledLines: Boolean = true,
    showBindingRings: Boolean = true,
    spineOnRight: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalNotebookPalette.current
    val shape = RoundedCornerShape(
        topStart = if (spineOnRight) 16.dp else 4.dp,
        bottomStart = if (spineOnRight) 16.dp else 4.dp,
        topEnd = if (spineOnRight) 4.dp else 16.dp,
        bottomEnd = if (spineOnRight) 4.dp else 16.dp
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = if (palette.isDark) 10.dp else 8.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.25f),
                spotColor = Color.Black.copy(alpha = 0.28f)
            )
            .clip(shape)
            .background(palette.pageBackground)
            .border(
                width = 0.8.dp,
                color = palette.ruledLine.copy(alpha = 0.75f),
                shape = shape
            )
            .drawBehind {
                val w = size.width
                val h = size.height

                // Faint horizontal ruled notebook lines
                if (showRuledLines) {
                    val lineSpacing = 32.dp.toPx()
                    var y = 64.dp.toPx()
                    while (y < h - 18.dp.toPx()) {
                        drawLine(
                            color = palette.ruledLine.copy(alpha = if (palette.isDark) 0.55f else 0.72f),
                            start = Offset(14.dp.toPx(), y),
                            end = Offset(w - 14.dp.toPx(), y),
                            strokeWidth = 1.dp.toPx()
                        )
                        y += lineSpacing
                    }

                    // Double vertical margin rule on the RTL start side (right edge)
                    val marginX = if (spineOnRight) w - 34.dp.toPx() else 34.dp.toPx()
                    drawLine(
                        color = palette.marginLine.copy(alpha = if (palette.isDark) 0.5f else 0.65f),
                        start = Offset(marginX, 0f),
                        end = Offset(marginX, h),
                        strokeWidth = 1.2.dp.toPx()
                    )
                }

                // Book spine crease shadow gradient along binding side
                val spineWidth = 28.dp.toPx()
                if (spineOnRight) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, palette.spineShadow),
                            startX = w - spineWidth,
                            endX = w
                        ),
                        topLeft = Offset(w - spineWidth, 0f),
                        size = Size(spineWidth, h)
                    )
                } else {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(palette.spineShadow, Color.Transparent),
                            startX = 0f,
                            endX = spineWidth
                        ),
                        topLeft = Offset(0f, 0f),
                        size = Size(spineWidth, h)
                    )
                }

                // Subtle outer page-edge highlight
                val edgeBrush = Brush.horizontalGradient(
                    colors = if (spineOnRight) {
                        listOf(palette.spineShadow.copy(alpha = 0.14f), Color.Transparent)
                    } else {
                        listOf(Color.Transparent, palette.spineShadow.copy(alpha = 0.14f))
                    },
                    startX = if (spineOnRight) 0f else w - 12.dp.toPx(),
                    endX = if (spineOnRight) 12.dp.toPx() else w
                )
                drawRect(
                    brush = edgeBrush,
                    topLeft = Offset(if (spineOnRight) 0f else w - 12.dp.toPx(), 0f),
                    size = Size(12.dp.toPx(), h)
                )

                // Subtle stitched binding holes along spine
                if (showBindingRings) {
                    val holeX = if (spineOnRight) w - 13.dp.toPx() else 13.dp.toPx()
                    val step = 52.dp.toPx()
                    var cy = 36.dp.toPx()
                    val holeColor = if (palette.isDark) Color(0xFF0A1017) else Color(0xFFCBBFA9)
                    while (cy < h - 24.dp.toPx()) {
                        drawRoundRect(
                            color = holeColor.copy(alpha = 0.72f),
                            topLeft = Offset(holeX - 4.dp.toPx(), cy - 2.5.dp.toPx()),
                            size = Size(8.dp.toPx(), 5.dp.toPx()),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                        drawRoundRect(
                            color = palette.deskBackground.copy(alpha = 0.65f),
                            topLeft = Offset(
                                if (spineOnRight) holeX else holeX - 11.dp.toPx(),
                                cy - 1.2.dp.toPx()
                            ),
                            size = Size(11.dp.toPx(), 2.4.dp.toPx()),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                        cy += step
                    }
                }
            }
            .fillMaxSize(),
        content = content
    )
}
