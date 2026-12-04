package com.example.madd7_writedrawapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.example.madd7_writedrawapp.ui.theme.LocalHighContrast

private val AppColors = lightColorScheme(
    primary = Amber,
    onPrimary = Ink,
    background = Bg,
    onBackground = Ink,
    surface = Bg,
    onSurface = Ink
)

@Composable
fun WriteDrawTheme(
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalHighContrast provides highContrast) {
        MaterialTheme(colorScheme = AppColors, content = content)
    }
}
