package com.cybite.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = CybiteRed,
    onPrimary = Color.White,
    primaryContainer = CybiteBlush2,
    onPrimaryContainer = CybiteRedDark,
    secondary = CybiteInk,
    onSecondary = Color.White,
    background = CybiteBlush,
    onBackground = CybiteInk,
    surface = Color.White,
    onSurface = CybiteInk,
    surfaceVariant = CybiteBlush2,
    onSurfaceVariant = CybiteGrey,
    outline = Color(0xFFE6D5D5)
)

private val CybiteShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun CybiteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = CybiteTypography,
        shapes = CybiteShapes,
        content = content
    )
}