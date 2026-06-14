package com.example.a216584_drnelson_project2.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TransitPrimary = Color(0xFF1B5E20)
private val TransitSecondary = Color(0xFF4CAF50)
private val TransitTertiary = Color(0xFFE8F5E9)

@Composable
fun TransitMateTheme(content: @Composable () -> Unit) {
    val colorScheme = lightColorScheme(
        primary = TransitPrimary,
        secondary = TransitSecondary,
        tertiary = TransitTertiary
    )
    MaterialTheme(colorScheme = colorScheme, content = content)
}