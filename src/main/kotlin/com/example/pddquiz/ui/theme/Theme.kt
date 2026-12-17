package com.example.pddquiz.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun PddTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.darkColorScheme(
            primary = PddColors.PrimaryGreen,
            surface = PddColors.CardPrimary,
            onSurface = PddColors.TextPrimary
        ),
        content = content
    )
}
