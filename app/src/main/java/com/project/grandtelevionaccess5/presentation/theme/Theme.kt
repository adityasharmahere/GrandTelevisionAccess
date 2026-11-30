package com.project.grandtelevionaccess5.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

@OptIn(ExperimentalTvMaterial3Api::class)
private val GtaDarkColorScheme = darkColorScheme(
    primary = Color(0xFFE50914),
    background = Color(0xFF0B0B0F),
    surface = Color(0xFF181820),
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun GtaTvTheme(content: @Composable () -> Unit) {
    // Project Requirement: Enforce Dark Mode everywhere (No light theme)
    MaterialTheme(
        colorScheme = GtaDarkColorScheme,
        content = content
    )
}
