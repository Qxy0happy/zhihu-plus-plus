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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.qxy0happy.zhihuplusnext.data.VoteUpState
import com.github.qxy0happy.zhihuplusnext.i18n.ContentStrings
import com.github.qxy0happy.zhihuplusnext.platform.UserMessageSink
import com.github.qxy0happy.zhihuplusnext.reading.ReadingPlaybackStatus
import com.github.qxy0happy.zhihuplusnext.reading.rememberReadingPlayerController
import com.github.qxy0happy.zhihuplusnext.runtime.platform.rememberSettingsStore
import com.github.qxy0happy.zhihuplusnext.theme.LocalAppSkinTokens
import com.github.qxy0happy.zhihuplusnext.ui.components.AppButton
import com.github.qxy0happy.zhihuplusnext.ui.components.AppDimens
import com.github.qxy0happy.zhihuplusnext.ui.components.AppIcon
import com.github.qxy0happy.zhihuplusnext.ui.components.AppIconButton
import com.github.qxy0happy.zhihuplusnext.ui.components.AppIconToggleButton
import com.github.qxy0happy.zhihuplusnext.ui.components.AppTextButton
import com.github.qxy0happy.zhihuplusnext.ui.components.AppTooltip
import com.github.qxy0happy.zhihuplusnext.ui.subscreens.FLOATING_BOTTOM_BAR_PREFERENCE_KEY
import com.github.qxy0happy.zhihuplusnext.uicomponents.generated.resources.Res
import com.github.qxy0happy.zhihuplusnext.uicomponents.generated.resources.ic_vote_down_24dp
import com.github.qxy0happy.zhihuplusnext.uicomponents.generated.resources.ic_vote_up_24dp
import com.github.qxy0happy.zhihuplusnext.util.formatCompactCount
import com.github.qxy0happy.zhihuplusnext.viewmodel.ArticleViewModel
import org.jetbrains.compose.resources.painterResource

/** 回答与想法共用两个计数动作和浮栏布局；只有实际支持的附加动作才进同一行。 */
@Composable
internal fun ContentActionDock(
    tag: String,
    reactionTag: String,
    reactionCount: Int,
    reactionSelected: Boolean,
    reactionEnabled: Boolean,
    reactionLabel: String,
    reactionStateDescription: String,
    onReaction: () -> Unit,
    commentsTag: String,
    commentCount: Int,
    onComments: () -> Unit,
    reactionPending: Boolean = false,
    playerPadding: Dp = 0.dp,
    aboveDock: @Composable ColumnScope.() -> Unit = {},
    moreActions: @Composable (Color) -> Unit = {},
) {
    val tokens = LocalAppSkinTokens.current
    val settings = rememberSettingsStore()
    val floating by rememberObservedSetting(settings, FLOATING_BOTTOM_BAR_PREFERENCE_KEY) {
        getBoolean(FLOATING_BOTTOM_BAR_PREFERENCE_KEY, false)
    }
    val actionColor = MaterialTheme.colorScheme.onSurfaceVariant
    val countButton = Modifier.widthIn(min = AppDimens.TouchTarget).height(AppDimens.TouchTarget)
    val buttonPadding = PaddingValues(horizontal = AppDimens.Space8)
    val dockItems: @Composable RowScope.() -> Unit = {
        AppTooltip(reactionLabel, above = true) {
            AppButton(
                onClick = onReaction,
                enabled = reactionEnabled,
                modifier = countButton.testTag(reactionTag).semantics {
                    selected = reactionSelected
                    stateDescription = reactionStateDescription
                    onClick(label = reactionLabel, action = null)
                },
                containerColor = if (reactionSelected) tokens.primary else Color.Transparent,
                contentColor = if (reactionSelected) tokens.onPrimary else actionColor,
                contentPadding = buttonPadding,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_vote_up_24dp),
                    contentDescription = reactionLabel,
                    modifier = Modifier.size(AppDimens.IconSizeMedium),
                )
                Spacer(Modifier.width(AppDimens.Space4))
                Text(
                    if (reactionPending) ContentStrings.submittingEllipsis else formatCompactCount(reactionCount),
                    style = tokens.footnote1,
                    maxLines = 1,
                )
            }
        }
        AppTextButton(
            onClick = onComments,
            modifier = countButton.testTag(commentsTag),
            contentColor = actionColor,
            contentPadding = buttonPadding,
        ) {
            AppIcon(
                Icons.AutoMirrored.Filled.Comment,
                contentDescription = ContentStrings.comments,
                modifier = Modifier.size(AppDimens.IconSizeMedium),
            )
            Spacer(Modifier.width(AppDimens.Space4))
            Text(formatCompactCount(commentCount), style = tokens.footnote1, maxLines = 1)
        }
        moreActions(actionColor)
    }
    if (floating) {
        Column(
            modifier = Modifier
                .padding(bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() + AppDimens.Space16 + playerPadding)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = AppDimens.PageHorizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            aboveDock()
            ReadingFloatingSurface(modifier = Modifier.testTag(tag)) {
                Row(
                    modifier = Modifier
                        .heightIn(min = AppDimens.TouchTarget)
                        .padding(horizontal = AppDimens.Space4),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.Space2),
                    verticalAlignment = Alignment.CenterVertically,
                    content = dockItems,
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = playerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            aboveDock()
            Surface(
                modifier = Modifier.fillMaxWidth().testTag(tag),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        thickness = AppDimens.Hairline,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = AppDimens.ContentMaxWidth)
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(horizontal = AppDimens.PageHorizontalPadding, vertical = AppDimens.Space4),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                            content = dockItems,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadingFloatingSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(AppDimens.Hairline, MaterialTheme.colorScheme.outlineVariant),
        content = content,
    )
}

@Composable
internal fun ArticleActionBar(
    viewModel: ArticleViewModel,
    onVote: (VoteUpState) -> Unit,
    userMessages: UserMessageSink,
    onShowComments: () -> Unit,
    onShowCollectionDialog: () -> Unit,
) {
    val tokens = LocalAppSkinTokens.current
    val readingPlayer = rememberReadingPlayerController()
    val playbackStatus = readingPlayer?.state?.value?.status
    val upvoted = viewModel.voteUpState == VoteUpState.Up
    ContentActionDock(
        tag = "article_action_dock",
        reactionTag = "article_vote_up",
        reactionCount = viewModel.voteUpCount,
        reactionSelected = upvoted,
        reactionEnabled = true,
        reactionLabel = ContentStrings.upvote,
        reactionStateDescription = if (upvoted) ContentStrings.upvoted else ContentStrings.notUpvoted,
        onReaction = { onVote(if (viewModel.voteUpState == VoteUpState.Up) VoteUpState.Neutral else VoteUpState.Up) },
        commentsTag = "article_comments",
        commentCount = viewModel.commentCount,
        onComments = onShowComments,
        aboveDock = {
            AnimatedVisibility(
                visible = playbackStatus == ReadingPlaybackStatus.Playing,
                modifier = Modifier.align(Alignment.End).padding(bottom = AppDimens.Space8),
            ) {
                ReadingFloatingSurface {
                    AppIconButton(
                        onClick = {
                            if (readingPlayer?.state?.value?.hasSession == true) readingPlayer.stop()
                            userMessages.showMessage(ContentStrings.readingStopped)
                        },
                        enabled = playbackStatus != null &&
                            playbackStatus != ReadingPlaybackStatus.Error &&
                            playbackStatus != ReadingPlaybackStatus.Initializing,
                        modifier = Modifier.size(AppDimens.TouchTarget).testTag("article_stop_tts"),
                    ) {
                        AppIcon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = ContentStrings.stopReading)
                    }
                }
            }
        },
        moreActions = { actionContentColor ->
            AppIconButton(
                onClick = onShowCollectionDialog,
                modifier = Modifier
                    .size(AppDimens.TouchTarget)
                    .testTag("article_collection")
                    .semantics {
                        selected = viewModel.isFavorited
                        stateDescription = if (viewModel.isFavorited) ContentStrings.saved else ContentStrings.notSaved
                    },
            ) {
                AppIcon(
                    if (viewModel.isFavorited) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = ContentStrings.manageCollections,
                    modifier = Modifier.size(AppDimens.IconSizeMedium),
                    tint = if (viewModel.isFavorited) tokens.primary else actionContentColor,
                )
            }
            AppIconToggleButton(
                checked = viewModel.voteUpState == VoteUpState.Down,
                onCheckedChange = { checked ->
                    onVote(if (checked) VoteUpState.Down else VoteUpState.Neutral)
                },
                modifier = Modifier
                    .size(AppDimens.TouchTarget)
                    .testTag("article_vote_down")
                    .semantics {
                        stateDescription = if (viewModel.voteUpState == VoteUpState.Down) ContentStrings.downvoted else ContentStrings.notDownvoted
                    },
                colors = IconButtonDefaults.iconToggleButtonColors(
                    contentColor = actionContentColor,
                    checkedContainerColor = tokens.primary,
                    checkedContentColor = tokens.onPrimary,
                ),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_vote_down_24dp),
                    contentDescription = ContentStrings.downvote,
                    modifier = Modifier.size(AppDimens.IconSizeMedium),
                )
            }
        },
    )
}
