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
        background = Color(0xFF17181A),
        surface = Color(0xFF1F2124),
        surfaceVariant = Color(0xFF2A2D31),
        onBackground = Color(0xFFECECEC),
        onSurface = Color(0xFFECECEC),
        onSurfaceVariant = Color(0xFFA0A4A8),
        primary = Color(0xFF3C8527),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF2A4A22),
        onPrimaryContainer = Color(0xFFFFFFFF),
        secondary = Color(0xFFB8BCC0),
        onSecondary = Color(0xFF17181A),
        secondaryContainer = Color(0xFF2A2D31),
        onSecondaryContainer = Color(0xFFECECEC),
        surfaceContainerLowest = Color(0xFF141517),
        surfaceContainerLow = Color(0xFF1B1D1F),
        surfaceContainer = Color(0xFF222427),
        surfaceContainerHigh = Color(0xFF26282C),
        surfaceContainerHighest = Color(0xFF2E3135),
        outline = Color(0xFF44484D),
        outlineVariant = Color(0xFF303337),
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
