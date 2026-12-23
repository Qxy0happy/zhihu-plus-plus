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

import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.utils.MiuixIndication

@Composable
internal actual fun MiuixSkinIndication(enabled: Boolean, content: @Composable () -> Unit) {
    val color = MiuixTheme.colorScheme.onBackground
    val miuixIndication = remember(color) { MiuixIndication(color = color) }
    val indication = if (enabled) miuixIndication else LocalIndication.current
    // 只替换 Indication 值，不能移动 content 的组合位置。
    CompositionLocalProvider(LocalIndication provides indication, content = content)
}

@Composable
internal actual fun ThemeSkinHost(
    darkTheme: Boolean,
    baseColorScheme: ColorScheme,
    typography: Typography,
    backgroundColor: Color,
    amoledTheme: Boolean,
    content: @Composable (ColorScheme, Typography, AppSkinTokens) -> Unit,
) {
    val controller = remember(darkTheme) {
        ThemeController(
            colorSchemeMode = if (darkTheme) ColorSchemeMode.Dark else ColorSchemeMode.Light,
            isDark = darkTheme,
        )
    }
    MiuixThemeHost(controller, baseColorScheme, amoledTheme) {
        val colors = zhihuColorScheme(baseColorScheme, backgroundColor, useMiuixColors = false)
        val tokens = AppSkinTokens.material(colors, typography)
        content(colors, typography, tokens)
    }
}
