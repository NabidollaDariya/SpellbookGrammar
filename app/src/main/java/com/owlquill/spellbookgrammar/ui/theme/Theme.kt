package com.owlquill.spellbookgrammar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SpellbookColorScheme = darkColorScheme(
    primary = MagicGold,
    onPrimary = MidnightBg,
    secondary = SapphireBlue,
    onSecondary = Parchment,
    background = MidnightBg,
    onBackground = Parchment,
    surface = DeepCard,
    onSurface = Parchment,
    surfaceVariant = DeepCardElevated,
    onSurfaceVariant = ParchmentMuted,
    error = ErrorCrimson,
    onError = Color.White
)

@Composable
fun SpellbookGrammarTheme(
    accentColor: Color = MagicGold,
    content: @Composable () -> Unit
) {
    val dynamicScheme = SpellbookColorScheme.copy(
        primary = accentColor
    )
    MaterialTheme(
        colorScheme = dynamicScheme,
        content = content
    )
}
