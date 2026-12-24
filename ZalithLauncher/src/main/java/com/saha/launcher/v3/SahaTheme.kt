package com.saha.launcher.v3

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

enum class SahaAccentPreset(
    val label: String,
    val primary: Color,
    val secondary: Color,
    val glow: Color
) {
    ACCRETION("Lubang Hitam", Color(0xFFFFA43A), Color(0xFFFFE2B8), Color(0x66FFA43A)),
    CRIMSON("Crimson", Color(0xFFFF1744), Color(0xFFFF6E40), Color(0x66FF1744)),
    CYAN("Cyber Cyan", Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0x6600E5FF)),
    MONO("AMOLED Mono", Color(0xFFFFFFFF), Color(0xFFB0BEC5), Color(0x55FFFFFF))
}

object SahaUiConfig {
    var accent by mutableStateOf(SahaAccentPreset.ACCRETION)
    var blackholeIntensity by mutableStateOf(0.85f)
    var showBlackhole by mutableStateOf(true)
}

fun buildSahaGlassColorScheme(accent: SahaAccentPreset): ColorScheme {
    return darkColorScheme(
        primary = accent.primary,
        onPrimary = if (accent == SahaAccentPreset.MONO || accent == SahaAccentPreset.ACCRETION) Color.Black else Color.White,
        primaryContainer = accent.primary.copy(alpha = 0.22f),
        onPrimaryContainer = Color.White,
        secondary = accent.secondary,
        onSecondary = Color.Black,
        secondaryContainer = Color(0xCC161622),
        onSecondaryContainer = Color.White,
        tertiary = accent.secondary,
        background = Color.Transparent,
        onBackground = Color.White,
        surface = Color(0x8807070C),
        onSurface = Color.White,
        surfaceVariant = Color(0xB30E0E16),
        onSurfaceVariant = Color(0xFFCCCCCC),
        surfaceContainerLowest = Color(0x66040407),
        surfaceContainerLow = Color(0x8809090F),
        surfaceContainer = Color(0xA60D0D16),
        surfaceContainerHigh = Color(0xBF12121D),
        surfaceContainerHighest = Color(0xD9181826),
        outline = Color(0x38FFFFFF),
        outlineVariant = Color(0x22FFFFFF)
    )
}

@Composable
fun SahaThemeOverride(content: @Composable () -> Unit) {
    val scheme = remember(SahaUiConfig.accent) {
        buildSahaGlassColorScheme(SahaUiConfig.accent)
    }
    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}
