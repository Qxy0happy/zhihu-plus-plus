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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.pageDown
import androidx.compose.ui.semantics.pageUp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.qxy0happy.zhihuplusnext.account.ZhihuAccountStore
import com.github.qxy0happy.zhihuplusnext.data.VoteUpState
import com.github.qxy0happy.zhihuplusnext.i18n.ContentStrings
import com.github.qxy0happy.zhihuplusnext.markdown.MarkdownSearchState
import com.github.qxy0happy.zhihuplusnext.markdown.RenderMarkdown
import com.github.qxy0happy.zhihuplusnext.navigation.Account
import com.github.qxy0happy.zhihuplusnext.navigation.Article
import com.github.qxy0happy.zhihuplusnext.navigation.ArticleType
import com.github.qxy0happy.zhihuplusnext.navigation.Navigator
import com.github.qxy0happy.zhihuplusnext.navigation.Question
import com.github.qxy0happy.zhihuplusnext.platform.UserMessageSink
import com.github.qxy0happy.zhihuplusnext.theme.AppSkinTokens
import com.github.qxy0happy.zhihuplusnext.ui.article.ArticleActionsMenu
import com.github.qxy0happy.zhihuplusnext.ui.article.ArticleBottomBarState
import com.github.qxy0happy.zhihuplusnext.ui.article.ArticleContentSearchState
import com.github.qxy0happy.zhihuplusnext.ui.article.ArticleTopBarState
import com.github.qxy0happy.zhihuplusnext.ui.article.ArticleVideoAttachmentContent
import com.github.qxy0happy.zhihuplusnext.ui.components.AppBackButton
import com.github.qxy0happy.zhihuplusnext.ui.components.AppButton
import com.github.qxy0happy.zhihuplusnext.ui.components.AppDialog
import com.github.qxy0happy.zhihuplusnext.ui.components.AppDimens
import com.github.qxy0happy.zhihuplusnext.ui.components.AppEmptyState
import com.github.qxy0happy.zhihuplusnext.ui.components.AppIcon
import com.github.qxy0happy.zhihuplusnext.ui.components.AppIconButton
import com.github.qxy0happy.zhihuplusnext.ui.components.AppScaffold
import com.github.qxy0happy.zhihuplusnext.ui.components.AppTextButton
import com.github.qxy0happy.zhihuplusnext.ui.components.ContentEndMarker
import com.github.qxy0happy.zhihuplusnext.ui.components.ContentSkeleton
import com.github.qxy0happy.zhihuplusnext.ui.components.LocalOnRequestContentRefresh
import com.github.qxy0happy.zhihuplusnext.ui.components.LocalSegmentSelectionTarget
import com.github.qxy0happy.zhihuplusnext.ui.components.PageTurnTarget
import com.github.qxy0happy.zhihuplusnext.ui.components.SegmentSelectionTarget
import com.github.qxy0happy.zhihuplusnext.ui.components.SkeletonLayout
import com.github.qxy0happy.zhihuplusnext.ui.components.appStableSafeDrawingWindowInsets
import com.github.qxy0happy.zhihuplusnext.ui.components.appStableStatusBarsPadding
import com.github.qxy0happy.zhihuplusnext.ui.components.appTitleClickActions
import com.github.qxy0happy.zhihuplusnext.ui.components.pageTurnViewportWithGuide
import com.github.qxy0happy.zhihuplusnext.ui.components.parseEmphasizedHtmlText
import com.github.qxy0happy.zhihuplusnext.viewmodel.ArticleAnswerSwitchData
import com.github.qxy0happy.zhihuplusnext.viewmodel.ArticleViewModel
import com.github.qxy0happy.zhihuplusnext.viewmodel.PageEnvironment
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
internal fun ArticleMainContent(
    article: Article,
    viewModel: ArticleViewModel,
    navigator: Navigator,
    readingPlayerOverlayPadding: Dp,
    environment: PageEnvironment,
    accountStore: ZhihuAccountStore,
    onVote: (VoteUpState) -> Unit,
    skin: AppSkinTokens,
    displayTitle: String,
    hasBody: Boolean,
    awaitingDetail: Boolean,
    scrollState: ScrollState,
    pinAnswerDate: Boolean,
    legacyWebViewActive: Boolean,
    userMessages: UserMessageSink,
    onTitleDoubleClick: () -> Unit,
    onShowComments: () -> Unit,
    onShowCollectionDialog: () -> Unit,
    showActionsMenu: Boolean,
    onActionsMenuVisibilityChange: (Boolean) -> Unit,
    showWebViewLimits: Boolean,
    onWebViewLimitsVisibilityChange: (Boolean) -> Unit,
    onShowSummaryDialog: () -> Unit,
    onShowAigcFlagSheet: () -> Unit,
    onShowExportDialog: () -> Unit,
    onShowVoters: () -> Unit,
    markdownSearch: MarkdownSearchState,
    contentSearch: ArticleContentSearchState,
    topBarState: ArticleTopBarState,
    bottomBarState: ArticleBottomBarState,
    sharedData: ArticleAnswerSwitchData?,
    pageTurnTarget: PageTurnTarget,
    articleBringIntoViewSpec: BringIntoViewSpec,
    onRememberedScrollYSyncChange: (Boolean) -> Unit,
    onScrollRestoringChange: (Boolean) -> Unit,
    onContentReadyChange: (Boolean) -> Unit,
    answerDoubleTapModifier: Modifier,
    onAnswerDoubleTap: () -> Unit,
    bodyViewport: (@Composable (PaddingValues, @Composable () -> Unit) -> Unit)?,
) {
    val density = LocalDensity.current
    var collapsedTitleThresholdPx by remember(viewModel) { mutableIntStateOf(Int.MAX_VALUE) }
    val collapsedTitleVisible by remember(scrollState, viewModel) {
        derivedStateOf {
            val threshold = collapsedTitleThresholdPx
            threshold != Int.MAX_VALUE && scrollState.value >= threshold
        }
    }
    ReadingPlayerBottomBarHeightEffect {
        with(density) { bottomBarState.visibleHeightPx.toDp() }
    }
    val questionId = viewModel.questionId.takeIf { it > 0 } ?: article.questionId
    val onOpenQuestion: (() -> Unit)? = if (article.type == ArticleType.Answer && questionId > 0 && displayTitle.isNotBlank()) {
        { navigator.onNavigate(Question(questionId, displayTitle)) }
    } else {
        null
    }
    AppScaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = appStableSafeDrawingWindowInsets(),
        topBar = {
            ArticleMainTopBar(
                navigator = navigator,
                legacyWebViewActive = legacyWebViewActive,
                contentSearch = contentSearch,
                topBarState = topBarState,
                displayTitle = displayTitle,
                collapsedTitleVisible = collapsedTitleVisible,
                onOpenQuestion = onOpenQuestion,
                onTitleDoubleClick = onTitleDoubleClick,
                onWebViewLimitsVisibilityChange = onWebViewLimitsVisibilityChange,
                onActionsMenuVisibilityChange = onActionsMenuVisibilityChange,
            )
        },
        bottomBar = {
            ArticleMainBottomBar(
                viewModel = viewModel,
                onVote = onVote,
                userMessages = userMessages,
                bottomBarState = bottomBarState,
                readingPlayerOverlayPadding = readingPlayerOverlayPadding,
                onShowComments = onShowComments,
                onShowCollectionDialog = onShowCollectionDialog,
            )
        },
    ) { innerPadding ->
        if (showWebViewLimits) {
            ArticleWebViewLimitsDialog(
                navigator = navigator,
                onWebViewLimitsVisibilityChange = onWebViewLimitsVisibilityChange,
            )
        }
        ArticleMainActionsMenu(
            article = article,
            viewModel = viewModel,
            environment = environment,
            sharedData = sharedData,
            showActionsMenu = showActionsMenu,
            onActionsMenuVisibilityChange = onActionsMenuVisibilityChange,
            onShowSummaryDialog = onShowSummaryDialog,
            onShowAigcFlagSheet = onShowAigcFlagSheet,
            onShowExportDialog = onShowExportDialog,
        )

        CompositionLocalProvider(LocalBringIntoViewSpec provides articleBringIntoViewSpec) {
            @Composable
            fun ScrollableContent() {
                val a11yScrollScope = rememberCoroutineScope()
                val viewportTopPx = with(density) { innerPadding.calculateTopPadding().toPx() }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics {
                            pageDown {
                                if (!scrollState.canScrollForward) return@pageDown false
                                val step = (scrollState.viewportSize * 0.85f).toInt().coerceAtLeast(1)
                                a11yScrollScope.launch { scrollState.animateScrollTo((scrollState.value + step).coerceAtMost(scrollState.maxValue)) }
                                true
                            }
                            pageUp {
                                if (!scrollState.canScrollBackward) return@pageUp false
                                val step = (scrollState.viewportSize * 0.85f).toInt().coerceAtLeast(1)
                                a11yScrollScope.launch { scrollState.animateScrollTo((scrollState.value - step).coerceAtLeast(0)) }
                                true
                            }
                        }.verticalScroll(scrollState)
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .padding(top = AppDimens.Space8, bottom = AppDimens.Space16),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ArticleReadingSheet {
                        if (displayTitle.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = AppDimens.Space12),
                            ) {
                                ArticleReadingTitle(
                                    title = displayTitle,
                                    onOpenQuestion = onOpenQuestion,
                                    onTitleDoubleClick = onTitleDoubleClick,
                                    modifier = Modifier.onGloballyPositioned { coordinates ->
                                        val threshold = (
                                            coordinates.boundsInRoot().bottom +
                                                scrollState.value -
                                                viewportTopPx
                                        ).roundToInt()
                                        if (threshold != collapsedTitleThresholdPx) {
                                            collapsedTitleThresholdPx = threshold
                                        }
                                    },
                                )
                            }
                        }
                        ArticleMainHeader(viewModel, navigator, environment)
                        val ipInfo = viewModel.ipInfo?.takeIf { article.type == ArticleType.Answer && it.isNotBlank() }
                        if (hasBody || ipInfo != null) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(top = AppDimens.Space12),
                                verticalArrangement = Arrangement.spacedBy(AppDimens.Space8),
                            ) {
                                if (hasBody) {
                                    ArticleMainLoadState(viewModel, environment, skin, hasBody, awaitingDetail)
                                    ArticleMainMetadata(
                                        article = article,
                                        viewModel = viewModel,
                                        navigator = navigator,
                                        environment = environment,
                                        pinAnswerDate = pinAnswerDate,
                                        onShowVoters = onShowVoters,
                                    )
                                }
                                if (ipInfo != null) {
                                    Text(
                                        text = ContentStrings.ipLocation(ipInfo),
                                        modifier = Modifier.testTag(ARTICLE_IP_INFO_TAG),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }

                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = AppDimens.Space12)
                                .then(if (hasBody) answerDoubleTapModifier else Modifier),
                        ) {
                            when {
                                !hasBody -> {
                                    val preview = viewModel.previewHtml
                                    val excerpt = article.excerpt
                                    when {
                                        !legacyWebViewActive && !preview.isNullOrBlank() -> {
                                            RenderMarkdown(
                                                html = preview,
                                                modifier = Modifier.testTag("article_preview").articleMarkdownSelectionWorkaround(),
                                                scrollState = scrollState,
                                                enableScroll = false,
                                            )
                                        }

                                        !excerpt.isNullOrBlank() && !viewModel.hasLoaded -> {
                                            Text(
                                                text = parseEmphasizedHtmlText(excerpt, MaterialTheme.colorScheme.primary),
                                                style = skin.body2,
                                                modifier = Modifier.fillMaxWidth().testTag("article_preview"),
                                            )
                                        }
                                    }
                                    ArticleMainLoadState(viewModel, environment, skin, hasBody, awaitingDetail)
                                }

                                legacyWebViewActive -> {
                                    ArticleMainWebView(
                                        article = article,
                                        viewModel = viewModel,
                                        scrollState = scrollState,
                                        pinAnswerDate = pinAnswerDate,
                                        userMessages = userMessages,
                                        onWebViewLimitsVisibilityChange = onWebViewLimitsVisibilityChange,
                                        onRememberedScrollYSyncChange = onRememberedScrollYSyncChange,
                                        onScrollRestoringChange = onScrollRestoringChange,
                                        onAnswerDoubleTap = onAnswerDoubleTap,
                                    )
                                }

                                else -> {
                                    ArticleMainMarkdown(
                                        article = article,
                                        viewModel = viewModel,
                                        environment = environment,
                                        accountStore = accountStore,
                                        scrollState = scrollState,
                                        pinAnswerDate = pinAnswerDate,
                                        markdownSearch = markdownSearch,
                                        contentSearch = contentSearch,
                                        onContentReadyChange = onContentReadyChange,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Box(contentAlignment = Alignment.TopCenter) {
                if (bodyViewport == null) {
                    ScrollableContent()
                } else {
                    val safePadding = appStableSafeDrawingWindowInsets().asPaddingValues()
                    // 只扣仍可见的栏位；不缩短平时的正文滚动视口。
                    val viewportPadding = object : PaddingValues by innerPadding {
                        override fun calculateTopPadding(): Dp = maxOf(
                            safePadding.calculateTopPadding(),
                            innerPadding.calculateTopPadding() * (1f - topBarState.hiddenFraction.value),
                        )

                        override fun calculateBottomPadding(): Dp = maxOf(
                            safePadding.calculateBottomPadding(),
                            innerPadding.calculateBottomPadding() - with(density) {
                                if (bottomBarState.showSlot) bottomBarState.offset.value.toDp() else 0.dp
                            },
                        )
                    }
                    bodyViewport(viewportPadding) { ScrollableContent() }
                }
                ArticleMainOverlays(
                    innerPadding = innerPadding,
                    pageTurnTarget = pageTurnTarget,
                )
            }
        }
    }
}

@Composable
private fun ArticleMainTopBar(
    navigator: Navigator,
    legacyWebViewActive: Boolean,
    contentSearch: ArticleContentSearchState,
    topBarState: ArticleTopBarState,
    displayTitle: String,
    collapsedTitleVisible: Boolean,
    onOpenQuestion: (() -> Unit)?,
    onTitleDoubleClick: () -> Unit,
    onWebViewLimitsVisibilityChange: (Boolean) -> Unit,
    onActionsMenuVisibilityChange: (Boolean) -> Unit,
) {
    val shell = MaterialTheme.colorScheme.primaryContainer
    val shellContent = MaterialTheme.colorScheme.onPrimaryContainer
    val showCollapsedTitle = collapsedTitleVisible && displayTitle.isNotBlank()
    val collapsedTitleModifier = if (showCollapsedTitle) {
        Modifier
            .testTag(ARTICLE_COLLAPSED_TITLE_TAG)
            .semantics(mergeDescendants = true) {}
            .appTitleClickActions(
                onClick = onOpenQuestion,
                onDoubleClick = onTitleDoubleClick,
            )
    } else {
        Modifier
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { topBarState.heightPx = it.height.toFloat() }
            .graphicsLayer {
                val hidden = topBarState.hiddenFraction.value
                translationY = -size.height * hidden
                alpha = 1f - hidden
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(shell)
                .appStableStatusBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = AppDimens.ContentMaxWidth)
                    .fillMaxWidth()
                    .height(AppDimens.Space56)
                    .padding(horizontal = AppDimens.Space4),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppBackButton(
                    onClick = navigator.onNavigateBack,
                    modifier = Modifier.testTag(ARTICLE_BACK_BUTTON_TAG),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = shellContent,
                    ),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = AppDimens.Space8)
                        .then(collapsedTitleModifier),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    ArticleCollapsedTitle(
                        title = displayTitle,
                        visible = showCollapsedTitle,
                        color = shellContent,
                    )
                }
                AppIconButton(
                    onClick = {
                        if (legacyWebViewActive) onWebViewLimitsVisibilityChange(true) else contentSearch.show()
                    },
                    modifier = Modifier.testTag("article_search"),
                    colors = IconButtonDefaults.iconButtonColors(contentColor = shellContent),
                ) {
                    AppIcon(
                        Icons.Default.Search,
                        contentDescription = ContentStrings.searchContent,
                        modifier = Modifier.size(AppDimens.IconSizeMedium),
                    )
                }
                AppIconButton(
                    onClick = { onActionsMenuVisibilityChange(true) },
                    modifier = Modifier.testTag("article_actions_button"),
                    colors = IconButtonDefaults.iconButtonColors(contentColor = shellContent),
                ) {
                    AppIcon(
                        Icons.Filled.MoreVert,
                        contentDescription = ContentStrings.moreOptions,
                        modifier = Modifier.size(AppDimens.IconSizeMedium),
                    )
                }
            }
        }
        AnimatedVisibility(visible = contentSearch.visible) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center,
            ) {
                ArticleContentSearchPanel(state = contentSearch)
            }
        }
    }
}

@Composable
private fun ArticleCollapsedTitle(
    title: String,
    visible: Boolean,
    color: Color,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(150)),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ArticleReadingSheet(
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(AppDimens.CardCornerRadius)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.Space12),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = AppDimens.ContentMaxWidth)
                .fillMaxWidth()
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(AppDimens.Hairline, MaterialTheme.colorScheme.outlineVariant, shape)
                .padding(horizontal = AppDimens.Space20)
                .padding(top = AppDimens.Space24, bottom = AppDimens.Space16),
            content = content,
        )
    }
}

@Composable
private fun ArticleReadingTitle(
    title: String,
    onOpenQuestion: (() -> Unit)?,
    onTitleDoubleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .fillMaxWidth()
            .testTag(ARTICLE_FULL_TITLE_TAG)
            .semantics { heading() }
            .appTitleClickActions(
                onClick = onOpenQuestion,
                onDoubleClick = onTitleDoubleClick,
            ),
    )
}

@Composable
private fun ArticleMainBottomBar(
    viewModel: ArticleViewModel,
    onVote: (VoteUpState) -> Unit,
    userMessages: UserMessageSink,
    bottomBarState: ArticleBottomBarState,
    readingPlayerOverlayPadding: Dp,
    onShowComments: () -> Unit,
    onShowCollectionDialog: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (bottomBarState.showSlot) {
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { bottomBarState.heightPx = it.height.toFloat() }
                    .graphicsLayer {
                        translationY = bottomBarState.offset.value
                        alpha = if (bottomBarState.heightPx > 0f) {
                            1f - (bottomBarState.offset.value / bottomBarState.heightPx)
                        } else {
                            1f
                        }
                    },
            ) {
                ArticleActionBar(
                    viewModel = viewModel,
                    onVote = onVote,
                    userMessages = userMessages,
                    onShowComments = onShowComments,
                    onShowCollectionDialog = onShowCollectionDialog,
                )
            }
        }
        Spacer(modifier = Modifier.height(readingPlayerOverlayPadding))
    }
}

@Composable
private fun ArticleWebViewLimitsDialog(
    navigator: Navigator,
    onWebViewLimitsVisibilityChange: (Boolean) -> Unit,
) {
    AppDialog(
        modifier = Modifier.testTag("article_webview_limitations"),
        title = ContentStrings.webviewDeprecated,
        summary = ContentStrings.webviewLimitations,
        confirmText = ContentStrings.goToSettings,
        onConfirm = {
            onWebViewLimitsVisibilityChange(false)
            navigator.onNavigate(Account.ReadingSettings(ARTICLE_USE_WEBVIEW_PREFERENCE_KEY))
        },
        dismissText = ContentStrings.gotIt,
        onDismissRequest = { onWebViewLimitsVisibilityChange(false) },
    )
}

@Composable
private fun ArticleMainActionsMenu(
    article: Article,
    viewModel: ArticleViewModel,
    environment: PageEnvironment,
    sharedData: ArticleAnswerSwitchData?,
    showActionsMenu: Boolean,
    onActionsMenuVisibilityChange: (Boolean) -> Unit,
    onShowSummaryDialog: () -> Unit,
    onShowAigcFlagSheet: () -> Unit,
    onShowExportDialog: () -> Unit,
) {
    ArticleActionsMenu(
        article = article,
        viewModel = viewModel,
        answerQueueFallbackProvider = sharedData?.navigator?.let { answerNavigator ->
            { limit -> answerNavigator.remainingAnswersSnapshot(article.id, limit) }
        },
        showMenu = showActionsMenu,
        onDismissRequest = { onActionsMenuVisibilityChange(false) },
        onRefreshRequest = { viewModel.loadArticle(environment, manual = true) },
        onSummaryRequest = {
            onShowSummaryDialog()
            viewModel.summary.request(environment)
        },
        onAigcFlagRequest = {
            onShowAigcFlagSheet()
            viewModel.aigc.loadFlagStatus(environment)
        },
        onExportRequest = onShowExportDialog,
    )
}

@Composable
private fun ArticleMainLoadState(
    viewModel: ArticleViewModel,
    environment: PageEnvironment,
    skin: AppSkinTokens,
    hasBody: Boolean,
    awaitingDetail: Boolean,
) {
    if (viewModel.loadError != null) {
        if (hasBody) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AppDimens.Space12)
                    .testTag(ARTICLE_LOAD_ERROR_TAG),
            ) {
                Text(
                    text = ContentStrings.refreshFailedContentKept,
                    style = skin.footnote1,
                    color = skin.onSurfaceVariantSummary,
                )
                AppTextButton(
                    text = ContentStrings.retry,
                    onClick = { viewModel.loadArticle(environment, manual = true) },
                    enabled = !viewModel.isLoading,
                    modifier = Modifier.testTag(ARTICLE_LOAD_RETRY_TAG),
                )
            }
        } else {
            AppEmptyState(
                title = ContentStrings.contentLoadFailed,
                description = viewModel.loadError,
                modifier = Modifier.testTag(ARTICLE_LOAD_ERROR_TAG),
                action = {
                    AppButton(
                        text = ContentStrings.retry,
                        onClick = { viewModel.loadArticle(environment, manual = true) },
                        enabled = !viewModel.isLoading,
                        modifier = Modifier.testTag(ARTICLE_LOAD_RETRY_TAG),
                    )
                },
            )
        }
    } else if (!hasBody && awaitingDetail) {
        ContentSkeleton(SkeletonLayout.Paragraph, Modifier.testTag(ARTICLE_LOADING_TAG), description = ContentStrings.loadingContent)
    } else if (!hasBody && !viewModel.isLoading && viewModel.hasLoaded) {
        AppEmptyState(
            title = ContentStrings.noBody,
            description = ContentStrings.noBodyDescription,
            modifier = Modifier.testTag(ARTICLE_EMPTY_TAG),
        )
    }
}

@Composable
private fun ArticleMainWebView(
    article: Article,
    viewModel: ArticleViewModel,
    scrollState: ScrollState,
    pinAnswerDate: Boolean,
    userMessages: UserMessageSink,
    onWebViewLimitsVisibilityChange: (Boolean) -> Unit,
    onRememberedScrollYSyncChange: (Boolean) -> Unit,
    onScrollRestoringChange: (Boolean) -> Unit,
    onAnswerDoubleTap: () -> Unit,
) {
    AppTextButton(
        text = ContentStrings.webviewLimitationsLink,
        onClick = { onWebViewLimitsVisibilityChange(true) },
        modifier = Modifier.testTag("article_webview_notice"),
    )
    ArticleWebViewContent(
        article = article,
        html = viewModel.content,
        title = viewModel.title,
        scrollState = scrollState,
        rememberedScrollY = viewModel.visit.scrollY,
        rememberedScrollYSync = viewModel.visit.scrollSynchronized,
        onRememberedScrollYSyncChange = onRememberedScrollYSyncChange,
        onScrollRestoringChange = onScrollRestoringChange,
        onImageLoadFailed = { userMessages.showMessage(ContentStrings.imageLoadReport) },
        onDoubleTap = onAnswerDoubleTap,
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
    ) {
        if (!pinAnswerDate || (article.type == ArticleType.Article && viewModel.ipInfo != null)) {
            ArticleFooterDivider()
        }
        if (!pinAnswerDate) {
            ArticleDateTexts(viewModel)
        }
        if (article.type == ArticleType.Article && viewModel.ipInfo != null) {
            Text(
                ContentStrings.ipLocation(viewModel.ipInfo),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
    Spacer(modifier = Modifier.height((16 + 36).dp))
}

@Composable
private fun ArticleMainMarkdown(
    article: Article,
    viewModel: ArticleViewModel,
    environment: PageEnvironment,
    accountStore: ZhihuAccountStore,
    scrollState: ScrollState,
    pinAnswerDate: Boolean,
    markdownSearch: MarkdownSearchState,
    contentSearch: ArticleContentSearchState,
    onContentReadyChange: (Boolean) -> Unit,
) {
    CompositionLocalProvider(
        LocalSegmentSelectionTarget provides SegmentSelectionTarget(
            contentId = article.id.toString(),
            contentType = when (article.type) {
                ArticleType.Answer -> "answer"
                ArticleType.Article -> "article"
            },
        ),
        LocalOnRequestContentRefresh provides {
            viewModel.loadArticle(environment)
        },
    ) {
        RenderMarkdown(
            html = viewModel.content,
            sourceHtml = viewModel.sourceContent,
            segmentCommentSnapshot = viewModel.segmentCommentSnapshot,
            modifier = Modifier
                .testTag("article_content")
                .articleMarkdownSelectionWorkaround(),
            scrollState = scrollState,
            selectable = true,
            enableScroll = false,
            searchState = markdownSearch.takeIf { contentSearch.visible },
            onContentReadyChange = onContentReadyChange,
            header = {},
            footer = {
                ArticleVideoAttachmentContent(viewModel.attachment)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start,
                ) {
                    if (!pinAnswerDate || (article.type == ArticleType.Article && viewModel.ipInfo != null)) {
                        ArticleFooterDivider()
                    }
                    if (!pinAnswerDate) {
                        ArticleDateTexts(viewModel)
                    }
                    if (article.type == ArticleType.Article && viewModel.ipInfo != null) {
                        Text(
                            ContentStrings.ipLocation(viewModel.ipInfo),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    if (accountStore.session.login && viewModel.paidContentActionVisible) {
                        AppTextButton(
                            text = if (viewModel.isLoadingFullContent) ContentStrings.loadingEllipsis else ContentStrings.loadFullContent,
                            onClick = { viewModel.loadFullContent(environment) },
                            enabled = !viewModel.isLoadingFullContent,
                        )
                    }
                }
                ContentEndMarker()
                Spacer(modifier = Modifier.height((16 + 36).dp))
            },
        )
    }
}

@Composable
private fun ArticleFooterDivider() {
    HorizontalDivider(
        modifier = Modifier.fillMaxWidth().padding(vertical = AppDimens.Space16),
        thickness = AppDimens.Hairline,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Composable
private fun ArticleMainOverlays(
    innerPadding: PaddingValues,
    pageTurnTarget: PageTurnTarget,
) {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .pageTurnViewportWithGuide(pageTurnTarget, PaddingValues()),
    )
}
