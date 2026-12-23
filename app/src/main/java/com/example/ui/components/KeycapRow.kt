package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PageBlock
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNotebookPalette

/**
 * Renders a keyboard shortcut card with Arabic title/description and 3D sculpted Keycaps.
 */
@Composable
fun ShortcutCard(
    block: PageBlock.Shortcut,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalNotebookPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (palette.isDark) palette.pageSurface.copy(alpha = 0.92f)
                else Color.White.copy(alpha = 0.72f)
            )
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = if (palette.isDark) 0.42f else 0.28f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(14.dp)
    ) {
        Text(
            text = block.title,
            style = MaterialTheme.typography.titleSmall,
            color = palette.inkPrimary,
            fontWeight = FontWeight.Bold
        )
        if (block.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = block.description,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkSecondary
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        KeycapComboRow(keys = block.keys, accentColor = accentColor)
    }
}

/**
 * Always displays keyboard combinations in natural Left-to-Right order (e.g., Win + D).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KeycapComboRow(
    keys: List<String>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalNotebookPalette.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        FlowRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            keys.forEachIndexed { index, keyLabel ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Keycap3D(label = keyLabel, accentColor = accentColor)
                    if (index < keys.lastIndex) {
                        Text(
                            text = "+",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = palette.inkSecondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Sculpted tactile 3D mechanical keyboard keycap with bottom skirt depth and top bevel sheen.
 */
@Composable
fun Keycap3D(
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalNotebookPalette.current
    val isWindowsKey = label.equals("Win", ignoreCase = true)
    val outerShape = RoundedCornerShape(9.dp)
    val capShape = RoundedCornerShape(7.dp)

    // Raised base skirt simulating 3D keycap thickness
    Box(
        modifier = modifier
            .clip(outerShape)
            .background(palette.keycapSide)
            .padding(start = 1.dp, end = 1.dp, top = 1.dp, bottom = 5.dp)
    ) {
        // Inner top face with subtle vertical sheen
        Row(
            modifier = Modifier
                .clip(capShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.keycapTop,
                            if (palette.isDark) palette.keycapTop.copy(alpha = 0.85f)
                            else Color(0xFFEDF1F6)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = palette.keycapBorder,
                    shape = capShape
                )
                .padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isWindowsKey) {
                WindowsPaneGlyph(
                    color = accentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isWindowsKey) accentColor else palette.keycapText,
                letterSpacing = 0.3.sp
            )
        }
    }
}

@Composable
private fun WindowsPaneGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val gap = size.width * 0.14f
        val cellW = (size.width - gap) / 2f
        val cellH = (size.height - gap) / 2f
        drawRect(color = color, topLeft = Offset(0f, 0f), size = Size(cellW, cellH))
        drawRect(color = color, topLeft = Offset(cellW + gap, 0f), size = Size(cellW, cellH))
        drawRect(color = color, topLeft = Offset(0f, cellH + gap), size = Size(cellW, cellH))
        drawRect(color = color, topLeft = Offset(cellW + gap, cellH + gap), size = Size(cellW, cellH))
    }
}
