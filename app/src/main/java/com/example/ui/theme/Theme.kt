package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.AccentOption

@Immutable
data class SnapColors(
    val isDark: Boolean,
    val background: Color,
    val card: Color,
    val cardElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val worthIt: Color = WorthItGreen,
    val regret: Color = RegretCoralRed
)

val LocalSnapColors = staticCompositionLocalOf {
    SnapColors(
        isDark = true,
        background = DarkBackground,
        card = DarkCard,
        cardElevated = DarkCardElevated,
        border = DarkBorder,
        textPrimary = DarkTextPrimary,
        textSecondary = DarkTextSecondary,
        accent = LocketGold,
        onAccent = Color.Black
    )
}

@Composable
fun SnapSpendTheme(
    isDarkTheme: Boolean = true,
    accent: AccentOption = AccentOption.GOLD,
    content: @Composable () -> Unit
) {
    val targetAccent = Color(if (isDarkTheme) accent.darkColorHex else accent.lightColorHex)
    val targetOnAccent = when {
        accent == AccentOption.MONOCHROME && isDarkTheme -> Color.Black
        accent == AccentOption.MONOCHROME && !isDarkTheme -> Color.White
        accent == AccentOption.GOLD -> Color.Black
        accent == AccentOption.GREEN -> Color.Black
        else -> Color.White
    }

    val animSpec = tween<Color>(durationMillis = 260, easing = FastOutSlowInEasing)

    val background by animateColorAsState(
        targetValue = if (isDarkTheme) DarkBackground else LightBackground,
        animationSpec = animSpec,
        label = "theme_background"
    )
    val card by animateColorAsState(
        targetValue = if (isDarkTheme) DarkCard else LightCard,
        animationSpec = animSpec,
        label = "theme_card"
    )
    val cardElevated by animateColorAsState(
        targetValue = if (isDarkTheme) DarkCardElevated else LightCardElevated,
        animationSpec = animSpec,
        label = "theme_card_elevated"
    )
    val border by animateColorAsState(
        targetValue = if (isDarkTheme) DarkBorder else LightBorder,
        animationSpec = animSpec,
        label = "theme_border"
    )
    val textPrimary by animateColorAsState(
        targetValue = if (isDarkTheme) DarkTextPrimary else LightTextPrimary,
        animationSpec = animSpec,
        label = "theme_text_primary"
    )
    val textSecondary by animateColorAsState(
        targetValue = if (isDarkTheme) DarkTextSecondary else LightTextSecondary,
        animationSpec = animSpec,
        label = "theme_text_secondary"
    )
    val accentColor by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = animSpec,
        label = "theme_accent"
    )
    val onAccentColor by animateColorAsState(
        targetValue = targetOnAccent,
        animationSpec = animSpec,
        label = "theme_on_accent"
    )

    val snapColors = SnapColors(
        isDark = isDarkTheme,
        background = background,
        card = card,
        cardElevated = cardElevated,
        border = border,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        accent = accentColor,
        onAccent = onAccentColor
    )

    val materialColorScheme = if (isDarkTheme) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = onAccentColor,
            background = background,
            onBackground = textPrimary,
            surface = card,
            onSurface = textPrimary,
            surfaceVariant = cardElevated,
            onSurfaceVariant = textSecondary,
            outline = border,
            error = RegretCoralRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = onAccentColor,
            background = background,
            onBackground = textPrimary,
            surface = card,
            onSurface = textPrimary,
            surfaceVariant = cardElevated,
            onSurfaceVariant = textSecondary,
            outline = border,
            error = RegretCoralRed,
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalSnapColors provides snapColors) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = SnapSpendTypography,
            content = content
        )
    }
}
