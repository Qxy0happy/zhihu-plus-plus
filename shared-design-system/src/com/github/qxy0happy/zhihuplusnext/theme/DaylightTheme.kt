/*
 * Zhihu++ - Free & Ad-Free Zhihu client for all platforms.
 * Copyright (C) 2024-2026, zly2006 <i@zly2006.me>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation (version 3 only).
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.github.qxy0happy.zhihuplusnext.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.github.qxy0happy.zhihuplusnext.designsystem.generated.resources.Res
import com.github.qxy0happy.zhihuplusnext.designsystem.generated.resources.noto_serif_sc_semibold
import org.jetbrains.compose.resources.Font

/**
 * 天光阅览室色板：深绿书架色承担外壳与选择，日光白承载正文，
 * 黄铜只用于本地规则、当前状态与关键动作，钢灰负责次要信息。
 */
private val DaylightLight = lightColorScheme(
    primary = Color(0xFF155C4B),
    onPrimary = Color(0xFFF5FBF8),
    primaryContainer = Color(0xFF0F3D34),
    onPrimaryContainer = Color(0xFFF3F7F3),
    inversePrimary = Color(0xFF8FD3BE),
    secondary = Color(0xFF85561D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFECDDC0),
    onSecondaryContainer = Color(0xFF3E2A0B),
    tertiary = Color(0xFF3F5F58),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC3E8DE),
    onTertiaryContainer = Color(0xFF0C2E27),
    background = Color(0xFFF3F6F2),
    onBackground = Color(0xFF1A2421),
    surface = Color(0xFFF3F6F2),
    onSurface = Color(0xFF1A2421),
    surfaceVariant = Color(0xFFE1E9E4),
    onSurfaceVariant = Color(0xFF52625C),
    surfaceTint = Color(0xFF155C4B),
    inverseSurface = Color(0xFF2A3631),
    inverseOnSurface = Color(0xFFE9F0EC),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFF7F8F89),
    outlineVariant = Color(0xFFCBD8D1),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF8FBF7),
    surfaceDim = Color(0xFFD8E1DC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFCF9),
    surfaceContainer = Color(0xFFEDF2EE),
    surfaceContainerHigh = Color(0xFFE7EEEA),
    surfaceContainerHighest = Color(0xFFDFE8E3),
)

private val DaylightDark = darkColorScheme(
    primary = Color(0xFF8FD3BE),
    onPrimary = Color(0xFF07382E),
    primaryContainer = Color(0xFF0C322B),
    onPrimaryContainer = Color(0xFFE9F4EF),
    inversePrimary = Color(0xFF155C4B),
    secondary = Color(0xFFE0B06A),
    onSecondary = Color(0xFF422B06),
    secondaryContainer = Color(0xFF5A3F17),
    onSecondaryContainer = Color(0xFFF7DFB8),
    tertiary = Color(0xFFB0D4CB),
    onTertiary = Color(0xFF1B3A33),
    tertiaryContainer = Color(0xFF324F48),
    onTertiaryContainer = Color(0xFFCCEBE2),
    background = Color(0xFF0A1310),
    onBackground = Color(0xFFE4EFEA),
    surface = Color(0xFF0A1310),
    onSurface = Color(0xFFE4EFEA),
    surfaceVariant = Color(0xFF1B2A25),
    onSurfaceVariant = Color(0xFFB2C4BC),
    surfaceTint = Color(0xFF8FD3BE),
    inverseSurface = Color(0xFFE4EFEA),
    inverseOnSurface = Color(0xFF26332E),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF8A9B94),
    outlineVariant = Color(0xFF31413B),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF263B34),
    surfaceDim = Color(0xFF0A1310),
    surfaceContainerLowest = Color(0xFF060B09),
    surfaceContainerLow = Color(0xFF0F1A16),
    surfaceContainer = Color(0xFF13211C),
    surfaceContainerHigh = Color(0xFF1A2B25),
    surfaceContainerHighest = Color(0xFF21352E),
)

internal fun daylightColorScheme(darkTheme: Boolean, amoledTheme: Boolean): ColorScheme {
    val scheme = if (darkTheme) DaylightDark else DaylightLight
    if (!darkTheme || !amoledTheme) return scheme
    return scheme.copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceDim = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF050A08),
        surfaceContainer = Color(0xFF07100D),
        surfaceContainerHigh = Color(0xFF0C1713),
        surfaceContainerHighest = Color(0xFF11201A),
        surfaceBright = Color(0xFF16261F),
    )
}

/**
 * 衬线题头使用随包携带的 Noto Serif SC（SIL OFL 1.1），
 * 无衬线正文与等宽数字负责手机上的扫读效率。
 */
@Composable
internal fun daylightTypography(): Typography {
    val displayFamily = FontFamily(
        Font(Res.font.noto_serif_sc_semibold, weight = FontWeight.SemiBold),
    )
    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 40.sp,
            lineHeight = 48.sp,
            letterSpacing = (-0.02).sp,
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 34.sp,
            lineHeight = 42.sp,
            letterSpacing = (-0.02).sp,
        ),
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 30.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.01).sp,
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            lineHeight = 36.sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 32.sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 30.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 30.sp,
            letterSpacing = (-0.01).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
        ),
        titleSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 26.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 25.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 20.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.02.sp,
            fontFeatureSettings = "tnum",
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.02.sp,
            fontFeatureSettings = "tnum",
        ),
    )
}
