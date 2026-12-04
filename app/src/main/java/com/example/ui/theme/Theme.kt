package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class QuizSemanticColors(
    val correct: Color,
    val correctContainer: Color,
    val incorrect: Color,
    val incorrectContainer: Color,
    val cardBorder: Color,
    val subtleBackground: Color,
)

val LocalQuizSemanticColors = staticCompositionLocalOf {
    QuizSemanticColors(
        correct = CorrectGreenLight,
        correctContainer = CorrectGreenContainerLight,
        incorrect = IncorrectRedLight,
        incorrectContainer = IncorrectRedContainerLight,
        cardBorder = SoftCreamBorder,
        subtleBackground = SoftCreamSurfaceVariant,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltPrimaryContainer,
    onPrimaryContainer = CobaltOnPrimaryContainer,
    secondary = AmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = AmberSecondaryContainer,
    onSecondaryContainer = AmberOnSecondaryContainer,
    tertiary = TealTertiary,
    onTertiary = Color.White,
    tertiaryContainer = TealTertiaryContainer,
    onTertiaryContainer = TealOnTertiaryContainer,
    background = WarmIvoryBackground,
    onBackground = InkCharcoal,
    surface = PurePaperSurface,
    onSurface = InkCharcoal,
    surfaceVariant = SoftCreamSurfaceVariant,
    onSurfaceVariant = MutedSlate,
    outline = SoftCreamBorder,
    error = IncorrectRedLight,
    onError = Color.White,
    errorContainer = IncorrectRedContainerLight,
    onErrorContainer = IncorrectRedLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltPrimaryDark,
    onPrimary = CobaltOnPrimaryContainer,
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = CobaltOnContainerDark,
    secondary = AmberSecondaryDark,
    onSecondary = Color(0xFF2B1700),
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = AmberOnContainerDark,
    tertiary = TealTertiaryDark,
    onTertiary = Color(0xFF002420),
    tertiaryContainer = TealContainerDark,
    onTertiaryContainer = TealOnContainerDark,
    background = MidnightBackground,
    onBackground = SoftPaperText,
    surface = MidnightSurface,
    onSurface = SoftPaperText,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = MutedCoolGray,
    outline = MidnightBorder,
    error = IncorrectRedDark,
    onError = Color(0xFF2B0808),
    errorContainer = IncorrectRedContainerDark,
    onErrorContainer = IncorrectRedDark,
)

private val LexiQuizShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LexiQuizTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) {
        QuizSemanticColors(
            correct = CorrectGreenDark,
            correctContainer = CorrectGreenContainerDark,
            incorrect = IncorrectRedDark,
            incorrectContainer = IncorrectRedContainerDark,
            cardBorder = MidnightBorder,
            subtleBackground = MidnightSurfaceVariant,
        )
    } else {
        QuizSemanticColors(
            correct = CorrectGreenLight,
            correctContainer = CorrectGreenContainerLight,
            incorrect = IncorrectRedLight,
            incorrectContainer = IncorrectRedContainerLight,
            cardBorder = SoftCreamBorder,
            subtleBackground = SoftCreamSurfaceVariant,
        )
    }

    CompositionLocalProvider(LocalQuizSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LexiQuizTypography,
            shapes = LexiQuizShapes,
            content = content,
        )
    }
}
