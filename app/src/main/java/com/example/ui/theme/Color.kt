package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Stationery Chapter Tab Colors
val TabNavy = Color(0xFF1D3557)
val TabTeal = Color(0xFF2A9D8F)
val TabAzure = Color(0xFF0078D4)
val TabAmber = Color(0xFFD97706)
val TabPlum = Color(0xFF6B4C9A)

// Bookmark Ribbon & Highlights
val BookmarkGoldLight = Color(0xFFD9820B)
val BookmarkGoldDark = Color(0xFFF5B942)
val DangerCrimson = Color(0xFFC0392B)

// Light Paper Palette
val DeskLight = Color(0xFFE4D9C5)
val PaperLight = Color(0xFFFCF7EB)
val PaperSurfaceLight = Color(0xFFF3ECDC)
val PaperLineLight = Color(0xFFD8E2EA)
val MarginLineLight = Color(0xFFE8A59A)
val InkPrimaryLight = Color(0xFF1A2533)
val InkSecondaryLight = Color(0xFF4F5E72)
val SpineShadowLight = Color(0x382B2118)
val KeycapTopLight = Color(0xFFFDFBF7)
val KeycapSideLight = Color(0xFFB8C0CC)
val KeycapBorderLight = Color(0xFFD0D7E2)
val KeycapTextLight = Color(0xFF1E293B)
val CmdBgLight = Color(0xFF141E2B)
val CmdTextLight = Color(0xFF7CE8FF)
val CmdCommentLight = Color(0xFF8CA0B8)
val TipBgLight = Color(0xFFFFF4D6)
val TipBorderLight = Color(0xFFE5A93B)

// Dark Paper Palette
val DeskDark = Color(0xFF0A1017)
val PaperDark = Color(0xFF161F2B)
val PaperSurfaceDark = Color(0xFF1D2838)
val PaperLineDark = Color(0xFF243244)
val MarginLineDark = Color(0xFF5D3A3E)
val InkPrimaryDark = Color(0xFFF3ECE0)
val InkSecondaryDark = Color(0xFF9FB1C6)
val SpineShadowDark = Color(0x70000000)
val KeycapTopDark = Color(0xFF2A3648)
val KeycapSideDark = Color(0xFF0E151E)
val KeycapBorderDark = Color(0xFF3E4E65)
val KeycapTextDark = Color(0xFFF3F7FC)
val CmdBgDark = Color(0xFF0B111A)
val CmdTextDark = Color(0xFF67E8F9)
val CmdCommentDark = Color(0xFF7D92AC)
val TipBgDark = Color(0xFF2B2416)
val TipBorderDark = Color(0xFFD4972A)

@Immutable
data class NotebookPalette(
    val isDark: Boolean,
    val deskBackground: Color,
    val pageBackground: Color,
    val pageSurface: Color,
    val ruledLine: Color,
    val marginLine: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val spineShadow: Color,
    val accent: Color,
    val bookmarkGold: Color,
    val keycapTop: Color,
    val keycapSide: Color,
    val keycapBorder: Color,
    val keycapText: Color,
    val cmdBackground: Color,
    val cmdText: Color,
    val cmdComment: Color,
    val tipBackground: Color,
    val tipBorder: Color
)

val LightNotebookPalette = NotebookPalette(
    isDark = false,
    deskBackground = DeskLight,
    pageBackground = PaperLight,
    pageSurface = PaperSurfaceLight,
    ruledLine = PaperLineLight,
    marginLine = MarginLineLight,
    inkPrimary = InkPrimaryLight,
    inkSecondary = InkSecondaryLight,
    spineShadow = SpineShadowLight,
    accent = TabAzure,
    bookmarkGold = BookmarkGoldLight,
    keycapTop = KeycapTopLight,
    keycapSide = KeycapSideLight,
    keycapBorder = KeycapBorderLight,
    keycapText = KeycapTextLight,
    cmdBackground = CmdBgLight,
    cmdText = CmdTextLight,
    cmdComment = CmdCommentLight,
    tipBackground = TipBgLight,
    tipBorder = TipBorderLight
)

val DarkNotebookPalette = NotebookPalette(
    isDark = true,
    deskBackground = DeskDark,
    pageBackground = PaperDark,
    pageSurface = PaperSurfaceDark,
    ruledLine = PaperLineDark,
    marginLine = MarginLineDark,
    inkPrimary = InkPrimaryDark,
    inkSecondary = InkSecondaryDark,
    spineShadow = SpineShadowDark,
    accent = Color(0xFF4CA6FF),
    bookmarkGold = BookmarkGoldDark,
    keycapTop = KeycapTopDark,
    keycapSide = KeycapSideDark,
    keycapBorder = KeycapBorderDark,
    keycapText = KeycapTextDark,
    cmdBackground = CmdBgDark,
    cmdText = CmdTextDark,
    cmdComment = CmdCommentDark,
    tipBackground = TipBgDark,
    tipBorder = TipBorderDark
)

val LocalNotebookPalette = staticCompositionLocalOf { LightNotebookPalette }
