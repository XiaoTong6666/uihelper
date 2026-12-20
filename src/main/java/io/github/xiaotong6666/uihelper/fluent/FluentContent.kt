/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor as MaterialLocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.composefluent.Colors
import io.github.composefluent.FluentTheme
import io.github.composefluent.darkColors
import io.github.composefluent.lightColors
import io.github.xiaotong6666.uihelper.mode.LocalFluentConfig

private val DefaultFluentAccent = Color(0xFF0078D4)
private val LocalFluentThemeInstalled = staticCompositionLocalOf { false }

internal fun resolveFluentColors(darkTheme: Boolean, accentColor: Color): Colors {
    val accent = if (accentColor == Color.Unspecified) DefaultFluentAccent else accentColor
    return if (darkTheme) darkColors(accent = accent) else lightColors(accent = accent)
}

/**
 * Windows 11 Mica-inspired base canvas: gently tints the neutral solid base with the active
 * accent color so pages feel calm and layered rather than flat gray or harsh black.
 */
internal fun fluentMicaPageColor(fluent: Colors): Color {
    val base = if (fluent.darkMode) Color(0xFF1A1A1D) else Color(0xFFF3F3F5)
    val tint = if (fluent.darkMode) fluent.shades.dark2 else fluent.shades.light3
    val fraction = if (fluent.darkMode) 0.03f else 0.02f
    return lerp(base, tint, fraction)
}

internal fun fluentMaterialShapes(): Shapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(3.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(4.dp),
)

/**
 * WinUI 3 / Fluent 2 type ramp adapted for Android Material 3 fallback slots so headings,
 * card titles, body copy, and captions share consistent weight and hierarchy.
 */
internal fun fluentMaterialTypography(): Typography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 40.sp, lineHeight = 48.sp, letterSpacing = (-0.5).sp),
    displayMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 42.sp, letterSpacing = (-0.25).sp),
    displaySmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = (-0.2).sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = (-0.15).sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
    titleSmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.1.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.1.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.1.sp),
)

internal fun fluentToMaterialColorScheme(
    fluent: Colors,
    baseScheme: ColorScheme,
): ColorScheme {
    val micaPage = fluentMicaPageColor(fluent)
    val cardSurface = if (fluent.darkMode) Color(0xFF232327) else Color(0xFFFFFFFF)
    val insetSurface = if (fluent.darkMode) Color(0xFF2B2B30) else Color(0xFFF6F6F8)
    val highestSurface = if (fluent.darkMode) Color(0xFF333339) else Color(0xFFECECF0)
    val cardBorder = if (fluent.darkMode) Color(0xFF36363C) else Color(0xFFE2E2E7)
    val dividerColor = if (fluent.darkMode) Color(0xFF323238) else Color(0xFFE6E6EB)
    val accent = fluent.fillAccent.default
    val containerTint = if (fluent.darkMode) accent.copy(alpha = 0.22f) else accent.copy(alpha = 0.12f)
    val onContainerTint = if (fluent.darkMode) fluent.shades.light2 else fluent.shades.dark2
    return baseScheme.copy(
        primary = accent,
        onPrimary = fluent.text.onAccent.primary,
        primaryContainer = containerTint,
        onPrimaryContainer = onContainerTint,
        inversePrimary = if (fluent.darkMode) fluent.shades.dark1 else fluent.shades.light2,
        secondary = fluent.text.accent.primary,
        onSecondary = fluent.text.onAccent.primary,
        secondaryContainer = if (fluent.darkMode) Color(0xFF313137) else Color(0xFFEAEAEE),
        onSecondaryContainer = fluent.text.text.primary,
        tertiary = fluent.system.attention,
        onTertiary = fluent.text.onAccent.primary,
        tertiaryContainer = fluent.system.attentionBackground,
        onTertiaryContainer = fluent.text.text.primary,
        error = if (fluent.darkMode) Color(0xFFF08A88) else Color(0xFFC42B1C),
        onError = fluent.text.onAccent.primary,
        errorContainer = if (fluent.darkMode) Color(0xFF3B2527) else Color(0xFFFDE7E9),
        onErrorContainer = if (fluent.darkMode) Color(0xFFF08A88) else Color(0xFFC42B1C),
        background = micaPage,
        onBackground = fluent.text.text.primary,
        surface = micaPage,
        onSurface = fluent.text.text.primary,
        surfaceVariant = insetSurface,
        onSurfaceVariant = fluent.text.text.secondary,
        surfaceTint = Color.Transparent,
        inverseSurface = fluent.text.text.primary,
        inverseOnSurface = micaPage,
        outline = cardBorder,
        outlineVariant = dividerColor,
        scrim = fluent.background.smoke.default,
        surfaceBright = cardSurface,
        surfaceDim = micaPage,
        surfaceContainerLowest = micaPage,
        surfaceContainerLow = cardSurface,
        surfaceContainer = cardSurface,
        surfaceContainerHigh = insetSurface,
        surfaceContainerHighest = highestSurface,
    )
}

/**
 * Installs [FluentTheme] once for a subtree while synchronizing Material's [MaterialLocalContentColor]
 * so mixed fallback components inherit Fluent's primary text contrast.
 */
@Composable
fun FluentContent(
    darkTheme: Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f,
    accentColor: Color = LocalFluentConfig.current.accentColor,
    useAcrylicPopup: Boolean = LocalFluentConfig.current.useAcrylicPopup,
    content: @Composable () -> Unit,
) {
    if (LocalFluentThemeInstalled.current) {
        content()
        return
    }
    val colors = remember(darkTheme, accentColor) {
        resolveFluentColors(darkTheme = darkTheme, accentColor = accentColor)
    }
    FluentTheme(
        colors = colors,
        useAcrylicPopup = useAcrylicPopup,
        compactMode = false,
    ) {
        CompositionLocalProvider(
            LocalFluentThemeInstalled provides true,
            MaterialLocalContentColor provides colors.text.text.primary,
            content = content,
        )
    }
}
