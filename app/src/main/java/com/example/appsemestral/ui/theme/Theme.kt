package com.example.appsemestral.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Paleta WIM 100 (magenta corporativo + morado terciario) ──────────────────
private val Rosa         = Color(0xFFD01890)   // primary
private val RosaOscuro   = Color(0xFF8B006A)   // onPrimaryContainer
private val RosaSuave    = Color(0xFFFFD6F0)   // primaryContainer
private val Turquesa     = Color(0xFF00796B)   // secondary
private val Morado       = Color(0xFF6E45C7)   // tertiary
private val Fondo        = Color(0xFFFFF3F9)   // background
private val Texto        = Color(0xFF22101B)   // onBackground / onSurface

private val LightColors = lightColorScheme(
    primary            = Rosa,
    onPrimary          = Color.White,
    primaryContainer   = RosaSuave,
    onPrimaryContainer = RosaOscuro,
    secondary          = Turquesa,
    onSecondary        = Color.White,
    secondaryContainer = Color(0xFFCCF0EB),
    onSecondaryContainer = Color(0xFF00201C),
    tertiary           = Morado,
    onTertiary         = Color.White,
    tertiaryContainer  = Color(0xFFEADDFF),
    onTertiaryContainer = Color(0xFF25006B),
    background         = Fondo,
    onBackground       = Texto,
    surface            = Color.White,
    onSurface          = Texto,
    surfaceVariant     = Color(0xFFF6E1EF),
    onSurfaceVariant   = Color(0xFF574050),
    outline            = Color(0xFF8E7083),
    outlineVariant     = Color(0xFFE2C5D6),
    surfaceContainerLowest  = Color.White,
    surfaceContainerLow     = Color(0xFFFFF0F7),
    surfaceContainer        = Color(0xFFFBE8F2),
    surfaceContainerHigh    = Color(0xFFF6E1EC),
    surfaceContainerHighest = Color(0xFFF1DBE7),
    inverseSurface     = Color(0xFF3C2D35),
    inverseOnSurface   = Color(0xFFFFEDF5),
    inversePrimary     = Color(0xFFFFAFDE),
    error              = Color(0xFFB3261E),
    errorContainer     = Color(0xFFFFDAD6),
    onErrorContainer   = Color(0xFF410002),
)

private val DarkColors = darkColorScheme(
    primary            = Color(0xFFFFAFDE),
    onPrimary          = Color(0xFF5E0046),
    primaryContainer   = Color(0xFF880D63),
    onPrimaryContainer = Color(0xFFFFD6F0),
    secondary          = Color(0xFF6DE3D9),
    onSecondary        = Color(0xFF003733),
    secondaryContainer = Color(0xFF00504A),
    onSecondaryContainer = Color(0xFF9CF2EA),
    tertiary           = Color(0xFFD0BCFF),
    onTertiary         = Color(0xFF381385),
    tertiaryContainer  = Color(0xFF4F2D9C),
    onTertiaryContainer = Color(0xFFEADDFF),
    background         = Color(0xFF1C1017),
    onBackground       = Color(0xFFF3DDE7),
    surface            = Color(0xFF1C1017),
    onSurface          = Color(0xFFF3DDE7),
    surfaceVariant     = Color(0xFF524249),
    onSurfaceVariant   = Color(0xFFD6C0CB),
    outline            = Color(0xFF9E8A95),
    outlineVariant     = Color(0xFF524249),
    surfaceContainerLowest  = Color(0xFF160C12),
    surfaceContainerLow     = Color(0xFF261A20),
    surfaceContainer        = Color(0xFF2A1E24),
    surfaceContainerHigh    = Color(0xFF35282F),
    surfaceContainerHighest = Color(0xFF40333A),
    error              = Color(0xFFFFB4AB),
    onError            = Color(0xFF690005),
)

// ── Escala tipográfica WIM 100 ───────────────────────────────────────────────
private val Wim100Typography = Typography(
    displayLarge  = TextStyle(fontWeight = FontWeight.Black,  fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = (-0.25).sp),
    displayMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 45.sp, lineHeight = 52.sp),
    displaySmall  = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 36.sp, lineHeight = 44.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium= TextStyle(fontWeight = FontWeight.Bold,   fontSize = 26.sp, lineHeight = 34.sp, letterSpacing = (-0.1).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge    = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp),
    titleMedium   = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.1.sp),
    titleSmall    = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    bodyLarge     = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium    = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall     = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    labelLarge    = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium   = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall    = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
)

@Composable
fun Wim100Theme(dynamicColor: Boolean = false, content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography  = Wim100Typography,
        content     = content,
    )
}
