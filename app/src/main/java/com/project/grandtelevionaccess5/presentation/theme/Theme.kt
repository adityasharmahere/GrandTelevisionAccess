package com.project.grandtelevionaccess5.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

val GtaBlack = Color(0xFF07090E)
val GtaSurface = Color(0xFF121621)
val GtaCardBg = Color(0xFF1A2030)
val GtaGreen = Color(0xFF4CAF50)
val GtaGold = Color(0xFFFFC107)
val GtaCrimson = Color(0xFFE50914)
val GtaTextSecondary = Color(0xFF9CA3AF)

@OptIn(ExperimentalTvMaterial3Api::class)
private val GtaDarkColorScheme = darkColorScheme(
    primary = GtaGreen,
    secondary = GtaGold,
    background = GtaBlack,
    surface = GtaSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun GtaTvTheme(content: @Composable () -> Unit) {
    // Strictly enforces Dark Mode everywhere as required by project scope
    MaterialTheme(
        colorScheme = GtaDarkColorScheme,
        content = content
    )
}