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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import coil3.compose.SubcomposeAsyncImage
import com.github.qxy0happy.zhihuplusnext.data.RecommendationMode
import com.github.qxy0happy.zhihuplusnext.i18n.FeedStrings
import com.github.qxy0happy.zhihuplusnext.ui.components.AppBadge
import com.github.qxy0happy.zhihuplusnext.ui.components.AppDimens
import com.github.qxy0happy.zhihuplusnext.ui.components.AppIcon
import com.github.qxy0happy.zhihuplusnext.ui.components.AppIconButton
import com.github.qxy0happy.zhihuplusnext.ui.components.AppSearchBar
import com.github.qxy0happy.zhihuplusnext.ui.components.AppSegmentBand
import com.github.qxy0happy.zhihuplusnext.ui.components.appStableStatusBarsPadding

@Composable
private fun HomeAccountAvatarAction(
    avatarUrl: String?,
    unreadCount: Int,
    showUnreadBadge: Boolean,
    onClick: () -> Unit,
) {
    val accountLabel = FeedStrings.account
    val shellContent = MaterialTheme.colorScheme.onPrimaryContainer
    AppIconButton(
        onClick = onClick,
        modifier = Modifier
            .size(AppDimens.TouchTarget)
            .testTag(HOME_ACCOUNT_BUTTON_TAG)
            .semantics { contentDescription = accountLabel },
        colors = IconButtonDefaults.iconButtonColors(contentColor = shellContent),
    ) {
        Box(
            modifier = Modifier.size(AppDimens.AvatarSizeCompact),
            contentAlignment = Alignment.Center,
        ) {
            /** Coil 错误槽会传递头像的最小尺寸，回退图标仍保持标准尺寸。 */
            val fallbackIcon: @Composable () -> Unit = {
                AppIcon(
                    Icons.Outlined.Person,
                    contentDescription = null,
                    modifier = Modifier.wrapContentSize().size(AppDimens.IconSizeMedium),
                    tint = shellContent,
                )
            }
            if (avatarUrl.isNullOrBlank()) {
                fallbackIcon()
            } else {
                SubcomposeAsyncImage(
                    model = avatarUrl,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize().clip(CircleShape),
                    error = { fallbackIcon() },
                    contentScale = ContentScale.Crop,
                )
            }
            if (showUnreadBadge && unreadCount > 0) {
                AppBadge(modifier = Modifier.align(Alignment.TopEnd).testTag(HOME_ACCOUNT_BADGE_TAG))
            }
        }
    }
}

/** 深绿书架色外壳：搜索与账号入口直接置于顶栏，不再采样滚动内容做磨砂。 */
@Composable
internal fun HomeScreenTopBar(
    avatarUrl: String?,
    unreadCount: Int,
    showUnreadBadge: Boolean,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
) {
    val shell = MaterialTheme.colorScheme.primaryContainer
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onPrimaryContainer) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(shell)
                .appStableStatusBarsPadding()
                .testTag(HOME_TOP_ACTIONS_TAG),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = AppDimens.ContentMaxWidth)
                    .fillMaxWidth()
                    .padding(top = AppDimens.Space8, bottom = AppDimens.Space8)
                    .padding(horizontal = AppDimens.PageHorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(AppDimens.Space8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppSearchBar(
                    hint = FeedStrings.search,
                    onClick = onSearchClick,
                    modifier = Modifier.weight(1f).testTag(HOME_SEARCH_BUTTON_TAG),
                )
                HomeAccountAvatarAction(
                    avatarUrl = avatarUrl,
                    unreadCount = unreadCount,
                    showUnreadBadge = showUnreadBadge,
                    onClick = onAccountClick,
                )
            }
        }
    }
}

/** 采光窗：四格推荐来源切换，当前来源用点亮面板标出，黄铜只在真实状态上出现。 */
@Composable
internal fun HomeRecommendationBand(
    mode: RecommendationMode,
    enabled: Boolean,
    onSelect: (RecommendationMode) -> Unit,
) {
    val shell = MaterialTheme.colorScheme.primaryContainer
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(shell)
            .padding(bottom = AppDimens.Space8),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppSegmentBand(
            titles = RecommendationMode.entries.map { it.shortName },
            selectedIndex = mode.ordinal,
            onSelect = { onSelect(RecommendationMode.entries[it]) },
            modifier = Modifier
                .widthIn(max = AppDimens.ContentMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = AppDimens.PageHorizontalPadding),
            enabled = enabled,
            testTags = RecommendationMode.entries.map { "home_recommendation_mode_${it.key}" },
        )
    }
}
