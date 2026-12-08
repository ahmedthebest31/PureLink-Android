package com.ahmedsamy.purelink.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// -- Button labels follow the active theme so every accent stays readable --
val ButtonLabel: Color
    @Composable get() = LocalPureLinkColors.current.onButtonActive

val ButtonSecondaryLabel: Color
    @Composable get() = LocalPureLinkColors.current.onButtonSecondary

val ButtonInactiveLabel: Color
    @Composable get() = LocalPureLinkColors.current.onButtonInactive

data class PureLinkColors(
    val accent: Color,
    val background: Color,
    val card: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textHint: Color,
    val textLight: Color,
    val textLighter: Color,
    val buttonActive: Color,
    val buttonInactive: Color,
    val buttonSecondary: Color,
    val onButtonActive: Color,
    val onButtonSecondary: Color,
    val onButtonInactive: Color,
    val divider: Color,
    val dividerSoft: Color,
    val statusPaused: Color
)

val MatrixColors = PureLinkColors(
    accent = MatrixGreen,
    background = MatrixBackground,
    card = MatrixCard,
    textPrimary = MatrixTextPrimary,
    textSecondary = MatrixTextSecondary,
    textMuted = MatrixTextMuted,
    textHint = MatrixTextMuted,
    textLight = MatrixTextLight,
    textLighter = MatrixTextLighter,
    buttonActive = MatrixButtonActive,
    buttonInactive = MatrixButtonInactive,
    buttonSecondary = MatrixButtonSecondary,
    divider = MatrixDividerDark,
    dividerSoft = MatrixDividerMedium,
    statusPaused = MatrixStatusPaused,
    onButtonActive = Color(0xFFFFFFFF),
    onButtonSecondary = Color(0xFFDDDDDD),
    onButtonInactive = Color(0xFFDDDDDD)
)

val AmberColors = PureLinkColors(
    accent = AmberAccent,
    background = AmberBackground,
    card = AmberBackground,
    textPrimary = AmberAccent,
    textSecondary = AmberSecondary,
    textMuted = AmberMuted,
    textHint = AmberMuted,
    textLight = AmberTextLight,
    textLighter = AmberTextLighter,
    buttonActive = AmberAccent,
    buttonInactive = Color(0xFF2A1D00),
    buttonSecondary = Color(0xFF4A3300),
    divider = Color(0xFF5C3D00),
    dividerSoft = Color(0xFF332200),
    statusPaused = AmberSecondary,
    onButtonActive = Color(0xFF0A0800),
    onButtonSecondary = Color(0xFFFFD04D),
    onButtonInactive = Color(0xFFFFD04D)
)

val DraculaColors = PureLinkColors(
    accent = DraculaAccent,
    background = DraculaBackground,
    card = DraculaBackground,
    textPrimary = DraculaTextPrimary,
    textSecondary = DraculaTextSecondary,
    textMuted = DraculaTextMuted,
    textHint = DraculaTextMuted,
    textLight = DraculaTextLight,
    textLighter = DraculaTextLighter,
    buttonActive = DraculaPurple,
    buttonInactive = DraculaButtonInactive,
    buttonSecondary = Color(0xFF2A2B38),
    divider = Color(0xFF4A4B5A),
    dividerSoft = Color(0xFF4A4B5A),
    statusPaused = DraculaTextSecondary,
    onButtonActive = Color(0xFF1E1F2B),
    onButtonSecondary = Color(0xFFCFCFDA),
    onButtonInactive = Color(0xFFCFCFDA)
)

val MonokaiColors = PureLinkColors(
    accent = MonokaiAccent,
    background = MonokaiBackground,
    card = MonokaiBackground,
    textPrimary = MonokaiTextPrimary,
    textSecondary = MonokaiTextSecondary,
    textMuted = MonokaiTextMuted,
    textHint = MonokaiTextMuted,
    textLight = MonokaiTextLight,
    textLighter = MonokaiTextLighter,
    buttonActive = MonokaiAccent,
    buttonInactive = MonokaiButtonInactive,
    buttonSecondary = MonokaiButtonSecondary,
    divider = Color(0xFF4E5240),
    dividerSoft = Color(0xFF4E5240),
    statusPaused = MonokaiTextSecondary,
    onButtonActive = Color(0xFF272822),
    onButtonSecondary = Color(0xFFE6DB74),
    onButtonInactive = Color(0xFFCDCDBD)
)

val LightColors = PureLinkColors(
    accent = LightPrimary,
    background = LightBackground,
    card = LightSurface,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextMuted,
    textHint = LightTextMuted,
    textLight = Color(0xFF333333),
    textLighter = LightTextLighter,
    buttonActive = LightButtonActive,
    buttonInactive = LightButtonInactive,
    buttonSecondary = LightButtonSecondary,
    divider = LightDivider,
    dividerSoft = LightDivider,
    statusPaused = LightTextLighter,
    onButtonActive = Color(0xFFFFFFFF),
    onButtonSecondary = Color(0xFF1A1A1A),
    onButtonInactive = Color(0xFF1A1A1A)
)

val HighContrastColors = PureLinkColors(
    accent = HCPrimary,
    background = HCBackground,
    card = HCSurface,
    textPrimary = HCTextPrimary,
    textSecondary = HCTextSecondary,
    textMuted = HCTextMuted,
    textHint = HCTextMuted,
    textLight = Color(0xFF333333),
    textLighter = HCTextLighter,
    buttonActive = HCButtonActive,
    buttonInactive = HCButtonInactive,
    buttonSecondary = HCButtonSecondary,
    divider = HCDivider,
    dividerSoft = Color(0xFF666666),
    statusPaused = HCTextLighter,
    onButtonActive = Color(0xFFFFFFFF),
    onButtonSecondary = Color(0xFFFFFFFF),
    onButtonInactive = Color(0xFF000000)
)

val LocalPureLinkColors = staticCompositionLocalOf { MatrixColors }