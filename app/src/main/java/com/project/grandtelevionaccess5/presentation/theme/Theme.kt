package com.project.grandtelevionaccess5.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

// Luxury Obsidian, Rexomi Violet & iOS 26 Liquid Glass Palette
val GtaBlack = Color(0xFF04060A)
val GtaSurface = Color(0xFF0B0F17)
val GtaCardBg = Color(0xFF121824)
val GtaViolet = Color(0xFF8B5CF6)      // Rexomi Electric Violet
val GtaMagenta = Color(0xFFEC4899)     // Vice Sunset Magenta
val GtaGreen = Color(0xFF34D399)       // Luminous Emerald
val GtaCyan = Color(0xFF38BDF8)        // Iridescent Ice Cyan
val GtaGold = Color(0xFFFBBF24)        // Apple Cinema Gold
val GtaCrimson = Color(0xFFFB7185)     // Rose Coral Alert
val GtaTextPrimary = Color(0xFFF8FAFC)
val GtaTextSecondary = Color(0xFF94A3B8)
val GtaGlassTint = Color(0xFF101726)

@OptIn(ExperimentalTvMaterial3Api::class)
private val GtaDarkColorScheme = darkColorScheme(
    primary = GtaViolet,
    secondary = GtaGold,
    tertiary = GtaCyan,
    background = GtaBlack,
    surface = GtaSurface,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = GtaTextPrimary,
    onSurface = GtaTextPrimary
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun GtaTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GtaDarkColorScheme,
        content = content
    )
}
