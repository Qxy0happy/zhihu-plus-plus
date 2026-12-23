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

import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/** 为内容子树提供统一的天光阅览室主题，不订阅设置或更改宿主系统栏。 */
@Composable
fun AppThemeContent(theme: AppTheme, content: @Composable () -> Unit) {
    val preferences = theme.snapshot
    val darkTheme = theme.isDarkTheme
    val amoledTheme = preferences.amoledTheme && darkTheme
    val colorScheme = daylightColorScheme(darkTheme, amoledTheme)

    ThemeSkinHost(
        darkTheme = darkTheme,
        baseColorScheme = colorScheme,
        typography = daylightTypography(),
        backgroundColor = colorScheme.background,
        amoledTheme = amoledTheme,
    ) { colors, typography, skinTokens ->
        CompositionLocalProvider(
            LocalAppTheme provides theme,
            LocalAppSkinTokens provides skinTokens,
            LocalMiuixStyle provides preferences.miuixStyle,
        ) {
            MaterialExpressiveTheme(
                colorScheme = colors,
                typography = typography,
            ) {
                MiuixSkinIndication(enabled = false, content = content)
            }
        }
    }
}
