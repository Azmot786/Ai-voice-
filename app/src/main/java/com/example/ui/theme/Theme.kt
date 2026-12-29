package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode(val label: String) {
    DARK("Dark Studio"),
    LIGHT("Light Paper"),
    SYSTEM("System"),
}

private val StudioDarkColorScheme = darkColorScheme(
    primary = ElectricCoral,
    onPrimary = Color(0xFF1A0905),
    primaryContainer = ElectricCoralDark,
    onPrimaryContainer = ElectricCoralLight,
    secondary = AcousticTeal,
    onSecondary = Color(0xFF04211D),
    secondaryContainer = AcousticTealDark,
    onSecondaryContainer = AcousticTealLight,
    tertiary = StudioAmber,
    onTertiary = Color(0xFF281804),
    tertiaryContainer = StudioAmberDark,
    onTertiaryContainer = StudioAmber,
    background = ObsidianBg,
    onBackground = InkLight,
    surface = StudioSurface,
    onSurface = InkLight,
    surfaceVariant = StudioSurfaceHigh,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceHigh,
    surfaceContainerHigh = StudioSurfaceHighest,
    surfaceContainerHighest = Color(0xFF323244),
    outline = StudioOutline,
    outlineVariant = StudioOutlineVariant,
    error = StudioError,
    onError = Color(0xFF290509),
    errorContainer = StudioErrorContainer,
    onErrorContainer = Color(0xFFFFB2BA),
)

private val StudioLightColorScheme = lightColorScheme(
    primary = CoralLightTheme,
    onPrimary = Color.White,
    primaryContainer = CoralContainerLight,
    onPrimaryContainer = Color(0xFF4A1205),
    secondary = TealLightTheme,
    onSecondary = Color.White,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = Color(0xFF05332F),
    tertiary = AmberLightTheme,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = Color(0xFF3B2002),
    background = PaperBg,
    onBackground = InkDark,
    surface = PaperSurface,
    onSurface = InkDark,
    surfaceVariant = PaperSurfaceHigh,
    onSurfaceVariant = InkDarkMuted,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = Color(0xFFF6F2EB),
    surfaceContainer = PaperSurfaceHigh,
    surfaceContainerHigh = PaperSurfaceHighest,
    surfaceContainerHighest = Color(0xFFDDD4C6),
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF4C0510),
)

val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AiVoiceTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) StudioDarkColorScheme else StudioLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = StudioShapes,
        content = content,
    )
}
