package com.example.studyplanner.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Indigo40,
    secondary = IndigoGrey40,
    tertiary = Teal40
)

private val DarkColors = darkColorScheme(
    primary = Indigo80,
    secondary = IndigoGrey80,
    tertiary = Teal80
)

/**
 * Supplies colours and typography to everything inside it.
 *
 * This is what MaterialTheme.typography.titleMedium and
 * MaterialTheme.colorScheme.error read further down the tree
 * (Material Design deck: a coherent colour system and type scale).
 *
 * It follows the phone's own light/dark setting. Making that a user
 * preference stored in DataStore is the storage workshop, not this feature.
 */
@Composable
fun StudyPlannerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
