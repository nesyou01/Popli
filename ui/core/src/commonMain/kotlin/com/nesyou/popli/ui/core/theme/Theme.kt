package com.nesyou.popli.ui.core.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


val PopliIndigo = Color(0xFF4D43FF)
val PopliIndigoLight = Color(0xFFF1F2FD)
val PopliIndigoDark = Color(0xFF1B1B6B)


val LiveRed = Color(0xFFF23B3B)
val LiveRedContainer = Color(0xFFFFE3E3)
val EndsInRed = Color(0xFFF25C54)

val SuccessGreen = Color(0xFF008A13)
val SuccessGreenContainer = Color(0xFFE0FAE7)

val Ink = Color(0xFF0F1224)
val Slate = Color(0xFF6B7280)
val Mist = Color(0xFF9CA3AF)
val Cloud = Color(0xFFF3F4F8)
val Hairline = Color(0xFFE8EAF0)
val White = Color(0xFFFFFFFF)

private val LightColors: ColorScheme = lightColorScheme(
    primary = PopliIndigo,
    onPrimary = White,
    primaryContainer = PopliIndigoLight,
    onPrimaryContainer = PopliIndigo,

    secondary = Color(0xFFFDB53D),
    onSecondary = White,
    secondaryContainer = Color(0xFFFEF4E7),
    onSecondaryContainer = Color(0xFF6F4C25),

    tertiary = LiveRed,
    onTertiary = White,
    tertiaryContainer = LiveRedContainer,
    onTertiaryContainer = Color(0xFF7A1010),

    error = Color(0xFFFE111A),
    onError = White,
    errorContainer = Color(0xFFFEEDEE),
    onErrorContainer = Color(0xFF7A1010),

    background = White,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = Cloud,
    onSurfaceVariant = Slate,
    surfaceTint = PopliIndigo,

    surfaceContainerLowest = White,
    surfaceContainerLow = Color(0xFFF8F9FD),
    surfaceContainer = Cloud,
    surfaceContainerHigh = Color(0xFFEDEEF5),
    surfaceContainerHighest = Color(0xFFE6E8F0),

    outline = Mist,
    outlineVariant = Hairline,
    scrim = Color.Black
)

@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content,
        shapes = PopliShapes
    )
}