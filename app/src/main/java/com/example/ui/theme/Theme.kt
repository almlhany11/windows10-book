package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4CA6FF),
    onPrimary = Color(0xFF0A192F),
    secondary = BookmarkGoldDark,
    onSecondary = Color(0xFF1F1600),
    background = DeskDark,
    onBackground = InkPrimaryDark,
    surface = PaperDark,
    onSurface = InkPrimaryDark,
    surfaceVariant = PaperSurfaceDark,
    onSurfaceVariant = InkSecondaryDark,
    outline = PaperLineDark
)

private val LightColorScheme = lightColorScheme(
    primary = TabAzure,
    onPrimary = Color.White,
    secondary = BookmarkGoldLight,
    onSecondary = Color.White,
    background = DeskLight,
    onBackground = InkPrimaryLight,
    surface = PaperLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = PaperSurfaceLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = PaperLineLight
)

val NotebookShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun Win10BookTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val notebookPalette = if (darkTheme) DarkNotebookPalette else LightNotebookPalette

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalNotebookPalette provides notebookPalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = NotebookShapes,
            content = content
        )
    }
}
