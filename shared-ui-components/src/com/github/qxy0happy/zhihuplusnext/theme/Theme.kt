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

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.github.qxy0happy.zhihuplusnext.platform.SettingsStore
import com.github.qxy0happy.zhihuplusnext.runtime.platform.rememberSettingsStore
import com.github.qxy0happy.zhihuplusnext.ui.components.LocalAppOverlayVisibility
import com.github.qxy0happy.zhihuplusnext.ui.components.LocalAppSheetWindow
import com.github.qxy0happy.zhihuplusnext.ui.components.LocalAppTitleDoubleClickAction
import com.github.qxy0happy.zhihuplusnext.ui.components.LocalAppWindowModifier
import com.github.qxy0happy.zhihuplusnext.ui.components.rememberNavEntryOnTop
import com.github.qxy0happy.zhihuplusnext.ui.components.rememberPageTurnToStart
import com.github.qxy0happy.zhihuplusnext.ui.platform.exportTestTagsForUiAutomation

/** 固定换肤组合根；显式快照用于独立渲染，生产根观察自己的持久设置。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZhihuTheme(
    snapshot: ThemeSnapshot? = null,
    settings: SettingsStore? = if (snapshot == null) rememberSettingsStore() else null,
    content: @Composable () -> Unit,
) = AppLanguageHost(settings) {
    val preferences = snapshot ?: rememberThemeSnapshot(requireNotNull(settings)).value
    val theme = preferences.resolve(isSystemInDarkTheme(), platformDynamicThemeSeedColor())
    PlatformSystemBarEffect(theme.isDarkTheme)
    CompositionLocalProvider(
        LocalAppOverlayVisibility provides { rememberNavEntryOnTop() },
        LocalAppTitleDoubleClickAction provides { rememberPageTurnToStart() },
        LocalAppWindowModifier provides Modifier.exportTestTagsForUiAutomation(),
        LocalAppSheetWindow provides { _, _, sheet ->
            sheet()
        },
    ) {
        AppThemeContent(theme, content)
    }
}

/** 仅主题根订阅公开系统色源；返回强调色而非原始壁纸种子，无可用色源时返回 null。 */
@Composable
expect fun platformDynamicThemeSeedColor(): Color?

@Composable
expect fun PlatformSystemBarEffect(darkTheme: Boolean)

/** 深色外壳覆盖状态栏时临时切换图标明暗；离开或销毁时恢复主题默认。 */
@Composable
expect fun StatusBarIconAppearanceEffect(useLightIcons: Boolean)
