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

package com.github.qxy0happy.zhihuplusnext.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import com.github.qxy0happy.zhihuplusnext.navigation.NavDestination
import com.github.qxy0happy.zhihuplusnext.navigation.accountSettings
import com.github.qxy0happy.zhihuplusnext.navigation.contentBrowseEntries
import com.github.qxy0happy.zhihuplusnext.navigation.contentMainEntries
import com.github.qxy0happy.zhihuplusnext.navigation.feedSearchEntry
import com.github.qxy0happy.zhihuplusnext.navigation.historyEntry
import com.github.qxy0happy.zhihuplusnext.navigation.loginEntry
import com.github.qxy0happy.zhihuplusnext.navigation.mainNotificationEntries
import com.github.qxy0happy.zhihuplusnext.ui.navigation.AppNavHost
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import com.github.qxy0happy.zhihuplusnext.ui.navigation.AppNavEntryBuilder as NavEntryBuilder

internal fun NavEntryBuilder.mainStackPages(
    navHost: AppNavHost,
    currentDestination: NavDestination?,
    innerPadding: PaddingValues,
    swipeBack: NavSwipeDirection,
    reloadBottomBarPreferences: () -> Unit,
    blocklistSettingsNlpContent: @Composable (onNavigateBack: () -> Unit) -> Unit,
) {
    loginEntry(navHost, swipeBack)
    contentMainEntries(swipeBack)
    historyEntry(currentDestination, swipeBack)
    feedSearchEntry(swipeBack)
    contentBrowseEntries(innerPadding, swipeBack)
    accountSettings(reloadBottomBarPreferences, blocklistSettingsNlpContent, swipeBack)
    mainNotificationEntries(swipeBack)
}
