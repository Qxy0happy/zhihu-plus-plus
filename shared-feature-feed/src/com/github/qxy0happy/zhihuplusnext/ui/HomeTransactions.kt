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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import com.github.qxy0happy.zhihuplusnext.i18n.FeedStrings
import com.github.qxy0happy.zhihuplusnext.theme.LocalAppSkinTokens
import com.github.qxy0happy.zhihuplusnext.theme.LocalAppTheme
import com.github.qxy0happy.zhihuplusnext.ui.components.AppButton
import com.github.qxy0happy.zhihuplusnext.ui.components.AppCard
import com.github.qxy0happy.zhihuplusnext.ui.components.AppDimens
import com.github.qxy0happy.zhihuplusnext.ui.components.AppIcon
import com.github.qxy0happy.zhihuplusnext.ui.components.AppTextButton

internal data class HomeTransaction(
    val key: String,
    val title: String,
    val content: String?,
    val icon: ImageVector? = null,
    val acceptText: String?,
    val onAccept: (() -> Unit)?,
    val dismissText: String,
    val onDismiss: () -> Unit,
)

@Composable
internal fun HomeScreenTransactionsToggle(
    transactions: List<HomeTransaction>,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val skin = LocalAppSkinTokens.current
    AppCard(
        onClick = onClick,
        containerColor = if (LocalAppTheme.current.isDarkTheme) MaterialTheme.colorScheme.surfaceContainerHighest else skin.surfaceContainer,
        contentColor = skin.onSurface,
        modifier = Modifier
            .padding(horizontal = AppDimens.PageHorizontalPadding, vertical = AppDimens.Space4)
            .fillMaxWidth()
            .testTag("home_transactions_toggle")
            .semantics { stateDescription = if (expanded) FeedStrings.expanded else FeedStrings.collapsed },
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val density = LocalDensity.current
            val measurer = rememberTextMeasurer()
            val countText = FeedStrings.updatesCount(transactions.size)
            val countWidthPx = measurer
                .measure(
                    countText,
                    skin.footnote2,
                    maxLines = 1,
                    softWrap = false,
                ).size.width
            val titleStyle = skin.body2.copy(fontWeight = FontWeight.SemiBold)
            val fixedRowWidthPx = with(density) {
                (AppDimens.Space16 * 2 + AppDimens.IconSizeMedium * 2 + AppDimens.Space12 * 3).roundToPx()
            }
            val titleBudgetPx = (constraints.maxWidth - fixedRowWidthPx - countWidthPx).coerceAtLeast(0)
            val titleFitsSingleRow = remember(FeedStrings.updatesTitle, titleStyle, titleBudgetPx, density.fontScale) {
                FeedStrings.updatesTitle.split(' ').all { word ->
                    word.isEmpty() ||
                        measurer.measure(word, titleStyle, maxLines = 1, softWrap = false).size.width <= titleBudgetPx
                }
            }
            if (titleFitsSingleRow) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = AppDimens.TouchTarget)
                        .padding(horizontal = AppDimens.Space16, vertical = AppDimens.Space12),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.Space12),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(
                        Icons.Default.Notifications,
                        contentDescription = null,
                        tint = skin.primary,
                        modifier = Modifier.size(AppDimens.IconSizeMedium),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.Space4),
                    ) {
                        Text(FeedStrings.updatesTitle, style = skin.body2, fontWeight = FontWeight.SemiBold)
                        if (!expanded) {
                            Text(
                                transactions.first().title,
                                style = skin.footnote2,
                                color = skin.onSurfaceVariantSummary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Text(countText, style = skin.footnote2, color = skin.onSurfaceVariantSummary)
                    AppIcon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) FeedStrings.collapse else FeedStrings.expand,
                        tint = skin.onSurfaceVariantSummary,
                        modifier = Modifier.size(AppDimens.IconSizeMedium),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = AppDimens.TouchTarget)
                        .padding(horizontal = AppDimens.Space16, vertical = AppDimens.Space12),
                    verticalArrangement = Arrangement.spacedBy(AppDimens.Space4),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppDimens.Space12),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            tint = skin.primary,
                            modifier = Modifier.size(AppDimens.IconSizeMedium),
                        )
                        Text(
                            FeedStrings.updatesTitle,
                            style = skin.body2,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = AppDimens.IconSizeMedium + AppDimens.Space12),
                        horizontalArrangement = Arrangement.spacedBy(AppDimens.Space8),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!expanded) {
                            Text(
                                transactions.first().title,
                                style = skin.footnote2,
                                color = skin.onSurfaceVariantSummary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                        Text(
                            countText,
                            style = skin.footnote2,
                            color = skin.onSurfaceVariantSummary,
                            maxLines = 1,
                        )
                        AppIcon(
                            if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expanded) FeedStrings.collapse else FeedStrings.expand,
                            tint = skin.onSurfaceVariantSummary,
                            modifier = Modifier.size(AppDimens.IconSizeMedium),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomeTransactionRow(transaction: HomeTransaction) {
    val skin = LocalAppSkinTokens.current
    AppCard(
        containerColor = if (LocalAppTheme.current.isDarkTheme) MaterialTheme.colorScheme.surfaceContainerHighest else skin.surfaceContainer,
        contentColor = skin.onSurface,
        modifier = Modifier
            .padding(horizontal = AppDimens.PageHorizontalPadding, vertical = AppDimens.Space4)
            .fillMaxWidth()
            .testTag(transaction.key),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = AppDimens.Space16,
                vertical = AppDimens.Space16,
            ),
            maxItemsInEachRow = 1,
            horizontalArrangement = Arrangement.Start,
            verticalArrangement = Arrangement.spacedBy(AppDimens.Space12),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppDimens.Space12),
                verticalAlignment = Alignment.Top,
            ) {
                transaction.icon?.let { icon ->
                    AppIcon(
                        icon,
                        contentDescription = null,
                        tint = skin.primary,
                        modifier = Modifier.size(AppDimens.IconSizeMedium),
                    )
                }
                Text(
                    transaction.title,
                    style = skin.main,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
            }
            transaction.content?.let { text ->
                Text(
                    text,
                    style = skin.body2,
                    color = skin.onSurfaceVariantSummary,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppDimens.Space8, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(AppDimens.Space4),
            ) {
                AppTextButton(
                    text = transaction.dismissText,
                    onClick = transaction.onDismiss,
                    contentColor = skin.onSurfaceVariantSummary,
                    modifier = Modifier.testTag("${transaction.key}_dismiss"),
                )
                val onAccept = transaction.onAccept
                transaction.acceptText?.takeIf { onAccept != null }?.let { text ->
                    AppButton(
                        text = text,
                        onClick = { onAccept?.invoke() },
                        modifier = Modifier.testTag("${transaction.key}_accept"),
                    )
                }
            }
        }
    }
}
