package com.lt.calculator.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import com.lt.calculator.core.model.ThemeMode

@Immutable
data class LtExtendedColors(
    val isDark: Boolean,
    val bgPrimary: Color,
    val bgSecondary: Color,
    val bgTertiary: Color,
    val glassSurface: Color,
    val glassKey: Color,
    val glassKeyElevated: Color,
    val glassBorder: Color,
    val accentCyan: Color,
    val accentPurple: Color,
    val highlight: Color,
    val shiftAccent: Color,
    val alphaAccent: Color,
    val dangerAccent: Color,
    val successAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

val LocalLtColors = staticCompositionLocalOf {
    LtExtendedColors(
        isDark = true,
        bgPrimary = LtColors.DarkPrimaryBg,
        bgSecondary = LtColors.DarkSecondaryBg,
        bgTertiary = LtColors.DarkTertiaryBg,
        glassSurface = LtColors.DarkGlassSurface,
        glassKey = LtColors.DarkGlassKey,
        glassKeyElevated = LtColors.DarkGlassKeyElevated,
        glassBorder = LtColors.DarkGlassBorder,
        accentCyan = LtColors.NeonCyan,
        accentPurple = LtColors.ElectricPurple,
        highlight = LtColors.HighlightIce,
        shiftAccent = LtColors.ShiftAmber,
        alphaAccent = LtColors.AlphaRose,
        dangerAccent = LtColors.DangerRed,
        successAccent = LtColors.SuccessMint,
        textPrimary = LtColors.DarkTextPrimary,
        textSecondary = LtColors.DarkTextSecondary
    )
}

private val LtShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LTCalculatorTheme(
    themeMode: ThemeMode = ThemeMode.AMOLED_DARK,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = themeMode == ThemeMode.AMOLED_DARK
    val animSpec = tween<Color>(durationMillis = if (reducedMotion) 0 else 320)

    val bgPrimary = animateColorAsState(if (isDark) LtColors.DarkPrimaryBg else LtColors.LightPrimaryBg, animSpec, label = "bgPrimary").value
    val bgSecondary = animateColorAsState(if (isDark) LtColors.DarkSecondaryBg else LtColors.LightSecondaryBg, animSpec, label = "bgSecondary").value
    val bgTertiary = animateColorAsState(if (isDark) LtColors.DarkTertiaryBg else LtColors.LightTertiaryBg, animSpec, label = "bgTertiary").value
    val glassSurface = animateColorAsState(if (isDark) LtColors.DarkGlassSurface else LtColors.LightGlassSurface, animSpec, label = "glassSurface").value
    val glassKey = animateColorAsState(if (isDark) LtColors.DarkGlassKey else LtColors.LightGlassKey, animSpec, label = "glassKey").value
    val glassKeyElevated = animateColorAsState(if (isDark) LtColors.DarkGlassKeyElevated else LtColors.LightGlassKeyElevated, animSpec, label = "glassKeyElevated").value
    val glassBorder = animateColorAsState(if (isDark) LtColors.DarkGlassBorder else LtColors.LightGlassBorder, animSpec, label = "glassBorder").value
    val accentCyan = animateColorAsState(if (isDark) LtColors.NeonCyan else LtColors.LightAccentCyan, animSpec, label = "accentCyan").value
    val accentPurple = animateColorAsState(if (isDark) LtColors.ElectricPurple else LtColors.LightAccentPurple, animSpec, label = "accentPurple").value
    val highlight = animateColorAsState(if (isDark) LtColors.HighlightIce else LtColors.LightHighlight, animSpec, label = "highlight").value
    val textPrimary = animateColorAsState(if (isDark) LtColors.DarkTextPrimary else LtColors.LightTextPrimary, animSpec, label = "textPrimary").value
    val textSecondary = animateColorAsState(if (isDark) LtColors.DarkTextSecondary else LtColors.LightTextSecondary, animSpec, label = "textSecondary").value

    val extended = LtExtendedColors(
        isDark = isDark,
        bgPrimary = bgPrimary,
        bgSecondary = bgSecondary,
        bgTertiary = bgTertiary,
        glassSurface = glassSurface,
        glassKey = glassKey,
        glassKeyElevated = glassKeyElevated,
        glassBorder = glassBorder,
        accentCyan = accentCyan,
        accentPurple = accentPurple,
        highlight = highlight,
        shiftAccent = LtColors.ShiftAmber,
        alphaAccent = LtColors.AlphaRose,
        dangerAccent = LtColors.DangerRed,
        successAccent = LtColors.SuccessMint,
        textPrimary = textPrimary,
        textSecondary = textSecondary
    )

    val materialScheme = if (isDark) {
        darkColorScheme(
            primary = accentCyan,
            onPrimary = LtColors.DarkPrimaryBg,
            secondary = accentPurple,
            onSecondary = LtColors.DarkTextPrimary,
            tertiary = highlight,
            background = bgPrimary,
            onBackground = textPrimary,
            surface = bgSecondary,
            onSurface = textPrimary,
            surfaceVariant = bgTertiary,
            onSurfaceVariant = textSecondary,
            outline = glassBorder,
            error = LtColors.DangerRed
        )
    } else {
        lightColorScheme(
            primary = accentCyan,
            onPrimary = Color.White,
            secondary = accentPurple,
            onSecondary = Color.White,
            tertiary = highlight,
            background = bgPrimary,
            onBackground = textPrimary,
            surface = bgSecondary,
            onSurface = textPrimary,
            surfaceVariant = bgTertiary,
            onSurfaceVariant = textSecondary,
            outline = glassBorder,
            error = LtColors.DangerRed
        )
    }

    CompositionLocalProvider(LocalLtColors provides extended) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = LtTypography,
            shapes = LtShapes,
            content = content
        )
    }
}
