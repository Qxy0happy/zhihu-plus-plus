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

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.github.qxy0happy.zhihuplusnext.filter.ContentOpenFrom
import com.github.qxy0happy.zhihuplusnext.i18n.AppStrings
import com.github.qxy0happy.zhihuplusnext.navigation.Account
import com.github.qxy0happy.zhihuplusnext.navigation.Daily
import com.github.qxy0happy.zhihuplusnext.navigation.Follow
import com.github.qxy0happy.zhihuplusnext.navigation.Home
import com.github.qxy0happy.zhihuplusnext.navigation.HotList
import com.github.qxy0happy.zhihuplusnext.navigation.MyCollections
import com.github.qxy0happy.zhihuplusnext.navigation.OnlineHistory
import com.github.qxy0happy.zhihuplusnext.navigation.TopLevelDestination
import com.github.qxy0happy.zhihuplusnext.runtime.account.rememberZhihuAccountStore
import com.github.qxy0happy.zhihuplusnext.runtime.platform.rememberNotificationSettingsStore
import com.github.qxy0happy.zhihuplusnext.ui.components.BottomBarItem
import com.github.qxy0happy.zhihuplusnext.ui.components.NoOpPagerNestedScrollConnection
import com.github.qxy0happy.zhihuplusnext.ui.components.RefreshShortcutScope
import com.github.qxy0happy.zhihuplusnext.ui.state.rememberAccountUiState

/** 栏目、浏览器路径和外观共用同一个入口；文案在展示时按当前语言求值。 */
internal enum class MainTabPage(
    val bottomDestination: TopLevelDestination,
    val key: String,
    val label: () -> String,
    val icon: ImageVector,
) {
    HomePage(Home, "home", AppStrings::home, Icons.Filled.Home),
    FollowPage(Follow, "follow", AppStrings::following, Icons.Filled.Group),
    HotListPage(HotList, "hotlist", AppStrings::trending, Icons.Filled.Whatshot),
    DailyPage(Daily, "daily", AppStrings::daily, Icons.Filled.Newspaper),
    HistoryPage(OnlineHistory, "history", AppStrings::history, Icons.Filled.History),
    MyCollectionsPage(MyCollections, "my_collections", AppStrings::collections, Icons.Filled.Bookmarks),
    AccountPage(Account, "account", AppStrings::account, Icons.Filled.ManageAccounts),
}

internal fun mainTabPagesFor(keys: List<String>): List<MainTabPage> = keys
    .mapNotNull { key -> MainTabPage.entries.firstOrNull { it.bottomDestination.name == key } }
    .ifEmpty { listOf(MainTabPage.HomePage) }

/** 底栏与侧边栏共用的导航项；[onClick] 的第二个参数表示点击时该项是否已选中。 */
internal fun mainTabBarItems(
    items: List<MainTabPage>,
    current: TopLevelDestination?,
    onClick: (destination: TopLevelDestination, selected: Boolean) -> Unit,
): List<BottomBarItem> = items.map { page ->
    val destination = page.bottomDestination
    val selected = current?.let { it::class == destination::class } == true
    BottomBarItem(
        label = page.label(),
        icon = page.icon,
        testTag = "nav_tab_${destination.name.lowercase()}",
        selected = selected,
        onClick = { onClick(destination, selected) },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MainTabsPager(
    pagerState: PagerState,
    pages: List<MainTabPage>,
    isActive: Boolean,
    scrollToTopTrigger: Int,
    innerPadding: PaddingValues,
    showHomeTopActions: Boolean,
) {
    val accountStore = rememberZhihuAccountStore()
    val notificationSettings = rememberNotificationSettingsStore()
    val showUnreadBadge = notificationSettings.getUnreadBadgeEnabled()
    var sharedUnreadCount by remember(accountStore.client) { mutableIntStateOf(0) }
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        pageNestedScrollConnection = NoOpPagerNestedScrollConnection,
        overscrollEffect = null,
    ) { pageIndex ->
        val page = pages.getOrNull(pageIndex) ?: return@HorizontalPager
        RefreshShortcutScope(active = { isActive && !pagerState.isScrollInProgress && pagerState.currentPage == pageIndex }) {
            val active = isActive && pagerState.currentPage == pageIndex
            when (page) {
                MainTabPage.HomePage -> {
                    HomeScreen(
                        scrollToTopTrigger = scrollToTopTrigger,
                        innerPadding = innerPadding,
                        showTopActions = showHomeTopActions,
                        isActive = active,
                        onUnreadCountChange = { sharedUnreadCount = it },
                        accountSheet = { visible, dismiss, unreadCount, showBadge ->
                            AccountSettingSheet(visible, dismiss, unreadCount, showBadge)
                        },
                    )
                }

                MainTabPage.FollowPage -> {
                    FollowScreen(
                        scrollToTopTrigger = scrollToTopTrigger,
                        innerPadding = innerPadding,
                        parentPagerState = pagerState,
                        isActive = active,
                    )
                }

                MainTabPage.HotListPage -> {
                    HotListScreen(
                        innerPadding = innerPadding,
                        scrollToTopTrigger = scrollToTopTrigger,
                        isActive = active,
                    )
                }

                MainTabPage.DailyPage -> {
                    DailyScreen(
                        scrollToTopTrigger = scrollToTopTrigger,
                        innerPadding = innerPadding,
                        isActive = active,
                    )
                }

                MainTabPage.HistoryPage -> {
                    OnlineHistoryScreen(
                        isActive = active,
                        scrollToTopTrigger = scrollToTopTrigger,
                        innerPadding = innerPadding,
                    )
                }

                MainTabPage.MyCollectionsPage -> {
                    MyCollectionsTopLevelPage(
                        scrollToTopTrigger = scrollToTopTrigger,
                        innerPadding = innerPadding,
                        isActive = active,
                    )
                }

                MainTabPage.AccountPage -> {
                    AccountSettingScreen(
                        innerPadding = innerPadding,
                        unreadCount = sharedUnreadCount,
                        showUnreadBadge = showUnreadBadge,
                        isActive = active,
                    )
                }
            }
        }
    }
}

@Composable
private fun MyCollectionsTopLevelPage(
    scrollToTopTrigger: Int,
    innerPadding: PaddingValues,
    isActive: Boolean,
) {
    val account = rememberAccountUiState().value
    CollectionBrowseScreen(
        urlToken = account.urlToken,
        contentPadding = innerPadding,
        showBackButton = false,
        scrollToTopTrigger = scrollToTopTrigger,
        isActive = isActive,
    )
}

internal val TopLevelDestination.openFrom: String?
    get() = when (this) {
        Home -> ContentOpenFrom.HOME_FEED
        OnlineHistory -> ContentOpenFrom.HISTORY
        else -> null
    }
