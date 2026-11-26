package com.example.madd7_writedrawapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AppColors = lightColorScheme(
    primary = Amber,
    onPrimary = Ink,
    background = Bg,
    onBackground = Ink,
    surface = Bg,
    onSurface = Ink
)

@Composable
fun WriteDrawTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, content = content)
}