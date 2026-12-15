package com.example.futabaviewer.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Color(0xFF800000),
    onPrimary = Color.White,
    background = Color(0xFFFFFFEE),
    surface = Color(0xFFFFFFEE),
    surfaceVariant = Color(0xFFF0E0D6),
    onSurface = Color(0xFF800000),
    onSurfaceVariant = Color(0xFF4A2A2A),
    secondaryContainer = Color(0xFFEA8E8E),
    onSecondaryContainer = Color(0xFF400000),
)
private val Dark = darkColorScheme(
    primary = Color(0xFFEA8E8E),
    onPrimary = Color(0xFF400000),
    background = Color(0xFF1B1413),
    surface = Color(0xFF1B1413),
    surfaceVariant = Color(0xFF2E2321),
    onSurface = Color(0xFFF2E3DF),
    onSurfaceVariant = Color(0xFFD8C2BD),
    secondaryContainer = Color(0xFF5A2A2A),
    onSecondaryContainer = Color(0xFFFFDAD6),
)

/** 投稿内の色。ダークでは明るめにして背景との対比を確保する。 */
object PostColors {
    val quote @Composable get() = if (isSystemInDarkTheme()) Color(0xFFB5D36A) else Color(0xFF789922)
    val name @Composable get() = if (isSystemInDarkTheme()) Color(0xFF6FD3A0) else Color(0xFF117743)
    val subject @Composable get() = if (isSystemInDarkTheme()) Color(0xFFFF8A80) else Color(0xFFCC1105)
}

@Composable
fun FutabaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
