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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import com.github.qxy0happy.zhihuplusnext.data.Feed
import com.github.qxy0happy.zhihuplusnext.data.RecommendationMode
import com.github.qxy0happy.zhihuplusnext.data.target
import com.github.qxy0happy.zhihuplusnext.navigation.Navigator
import com.github.qxy0happy.zhihuplusnext.platform.UserMessageSink
import com.github.qxy0happy.zhihuplusnext.ui.components.AppDimens
import com.github.qxy0happy.zhihuplusnext.ui.components.AppScaffold
import com.github.qxy0happy.zhihuplusnext.ui.components.ContentSkeleton
import com.github.qxy0happy.zhihuplusnext.ui.components.FeedAuthorBlockRequest
import com.github.qxy0happy.zhihuplusnext.ui.components.FeedCard
import com.github.qxy0happy.zhihuplusnext.ui.components.FeedPullToRefresh
import com.github.qxy0happy.zhihuplusnext.ui.components.PageTurnTarget
import com.github.qxy0happy.zhihuplusnext.ui.components.PaginatedList
import com.github.qxy0happy.zhihuplusnext.ui.components.SkeletonLayout
import com.github.qxy0happy.zhihuplusnext.ui.components.pageTurnViewportWithGuide
import com.github.qxy0happy.zhihuplusnext.viewmodel.PaginationEnvironment
import com.github.qxy0happy.zhihuplusnext.viewmodel.feed.BaseFeedViewModel
import com.github.qxy0happy.zhihuplusnext.viewmodel.feed.HomeFeedInteractionViewModel
import com.github.qxy0happy.zhihuplusnext.viewmodel.local.LocalHomeFeedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreenFeedContent(
    pageBackground: Color,
    showTopActions: Boolean,
    recommendationMode: RecommendationMode,
    recommendationModeSelectable: Boolean,
    onRecommendationModeChange: (RecommendationMode) -> Unit,
    avatarUrl: String?,
    unreadCount: Int,
    showUnreadBadge: Boolean,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    accountSheet: @Composable () -> Unit,
    viewModel: BaseFeedViewModel,
    paginationEnvironment: PaginationEnvironment,
    listState: LazyListState,
    pageTurnTarget: PageTurnTarget,
    bottomPadding: Dp,
    registerKeyboardRefresh: Boolean,
    transactions: List<HomeTransaction>,
    transactionsExpanded: () -> Boolean,
    onTransactionsClick: () -> Unit,
    readingQueueSourceId: String,
    userMessages: UserMessageSink,
    onBlockByKeywords: (String, String?) -> Unit,
    onAuthorBlockRequest: (FeedAuthorBlockRequest) -> Unit,
    localHomeViewModel: LocalHomeFeedViewModel?,
    navigator: Navigator,
) {
    AppScaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = pageBackground,
        topBar = {
            if (!showTopActions) {
                return@AppScaffold
            }
            Column {
                HomeScreenTopBar(
                    avatarUrl = avatarUrl,
                    unreadCount = unreadCount,
                    showUnreadBadge = showUnreadBadge,
                    onSearchClick = onSearchClick,
                    onAccountClick = onAccountClick,
                )
                HomeRecommendationBand(
                    mode = recommendationMode,
                    enabled = recommendationModeSelectable,
                    onSelect = onRecommendationModeChange,
                )
            }
        },
    ) { scaffoldPadding ->
        accountSheet()

        FeedPullToRefresh(
            viewModel,
            paginationEnvironment,
            padding = PaddingValues(top = scaffoldPadding.calculateTopPadding(), bottom = bottomPadding),
            scrollState = listState,
            refreshButtonTag = HOME_REFRESH_BUTTON_TAG,
            registerKeyboardRefresh = registerKeyboardRefresh,
        ) { contentPadding ->
            PaginatedList(
                items = viewModel.displayItems,
                listState = listState,
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = AppDimens.ContentMaxWidth)
                    .align(Alignment.TopCenter)
                    .pageTurnViewportWithGuide(pageTurnTarget)
                    .testTag(HOME_FEED_LIST_TAG),
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding() + AppDimens.Space4,
                    bottom = contentPadding.calculateBottomPadding(),
                ),
                onLoadMore = { viewModel.loadMore(paginationEnvironment) },
                isEnd = { viewModel.isEnd },
                isLoading = { viewModel.isLoading },
                initialLoadingContent = { ContentSkeleton(SkeletonLayout.Feed) },
                loadError = { viewModel.errorMessage },
                onRetry = { viewModel.retry(paginationEnvironment) },
                key = { item -> item.stableKey },
                topContent = {
                    if (transactions.isNotEmpty()) {
                        item("home_transactions") {
                            HomeScreenTransactionsToggle(
                                transactions = transactions,
                                expanded = transactionsExpanded(),
                                onClick = onTransactionsClick,
                            )
                        }
                        if (transactionsExpanded()) {
                            transactions.forEach { transaction ->
                                item(transaction.key) {
                                    HomeTransactionRow(transaction)
                                }
                            }
                        }
                    }
                },
            ) { item ->
                FeedCard(
                    item,
                    readingQueueSourceId = readingQueueSourceId,
                    thumbnailUrl = (item.feed?.target as? Feed.AnswerTarget)?.thumbnail,
                    menuItems = { dismissMenu ->
                        FeedBlockMenuItems(
                            item = item,
                            viewModel = viewModel,
                            paginationEnvironment = paginationEnvironment,
                            userMessages = userMessages,
                            dismissMenu = dismissMenu,
                            onBlockByKeywords = onBlockByKeywords,
                            onAuthorBlockRequest = onAuthorBlockRequest,
                        )
                    },
                ) { clickedItem, destination ->
                    val feed = clickedItem.feed
                    if (feed != null) {
                        (viewModel as? HomeFeedInteractionViewModel)
                            ?.onUiContentClick(paginationEnvironment, feed)
                    } else {
                        localHomeViewModel?.onLocalItemOpened(clickedItem)
                    }
                    if (destination != null) {
                        navigator.onNavigate(destination)
                    }
                }
            }
        }
    }
}
