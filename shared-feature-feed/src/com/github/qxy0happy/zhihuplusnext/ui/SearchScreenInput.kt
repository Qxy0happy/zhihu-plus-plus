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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import com.github.qxy0happy.zhihuplusnext.i18n.FeedStrings
import com.github.qxy0happy.zhihuplusnext.theme.LocalAppSkinTokens
import com.github.qxy0happy.zhihuplusnext.ui.components.AppBackButton
import com.github.qxy0happy.zhihuplusnext.ui.components.AppBookcaseHeader
import com.github.qxy0happy.zhihuplusnext.ui.components.AppDimens
import com.github.qxy0happy.zhihuplusnext.ui.components.AppIcon
import com.github.qxy0happy.zhihuplusnext.ui.components.AppSearchClearButton
import com.github.qxy0happy.zhihuplusnext.ui.components.AppSearchField
import com.github.qxy0happy.zhihuplusnext.ui.components.AppSegmentBand
import com.github.qxy0happy.zhihuplusnext.ui.components.AppTextButton
import com.github.qxy0happy.zhihuplusnext.viewmodel.feed.SearchSuggestItem
import com.github.qxy0happy.zhihuplusnext.viewmodel.feed.SearchTab

@Composable
internal fun SearchScreenTopBar(
    searchText: TextFieldState,
    searchInputFocusRequester: FocusRequester,
    searchPlaceholder: String,
    onSearch: () -> Unit,
    onBack: () -> Unit,
    tabs: (@Composable () -> Unit)? = null,
) {
    val shellContent = MaterialTheme.colorScheme.onPrimaryContainer
    AppBookcaseHeader {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.Space8)
                .padding(top = AppDimens.Space8, bottom = AppDimens.Space8),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.Space4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppBackButton(
                onClick = onBack,
                modifier = Modifier.testTag(SEARCH_SCREEN_BACK_BUTTON_TAG),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = shellContent,
                ),
            )
            AppSearchField(
                state = searchText,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = AppDimens.TouchTarget)
                    .focusRequester(searchInputFocusRequester)
                    .testTag("search_input")
                    .semantics { contentDescription = searchPlaceholder },
                placeholder = searchPlaceholder,
                leadingIcon = {
                    AppIcon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(AppDimens.IconSizeMedium),
                    )
                },
                trailingIcon = if (searchText.text.isNotEmpty()) {
                    {
                        AppSearchClearButton(
                            onClick = {
                                searchText.clearText()
                                searchInputFocusRequester.requestFocus()
                            },
                            contentDescription = FeedStrings.clearInput,
                            modifier = Modifier
                                .size(AppDimens.TouchTarget)
                                .testTag("search_clear_button"),
                        )
                    }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                onKeyboardAction = { onSearch() },
            )
            AppTextButton(
                onClick = onSearch,
                enabled = searchText.text.isNotBlank(),
                modifier = Modifier.heightIn(min = AppDimens.TouchTarget).testTag("search_submit_button"),
                contentColor = shellContent,
                contentPadding = PaddingValues(horizontal = AppDimens.Space8),
            ) {
                Text(FeedStrings.search, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
        }
        tabs?.invoke()
    }
}

@Composable
internal fun SearchScreenTabs(
    searchTab: SearchTab,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entries = SearchTab.entries
    AppSegmentBand(
        titles = entries.map { it.label },
        selectedIndex = searchTab.ordinal,
        onSelect = onSelect,
        modifier = modifier.testTag("search_tabs"),
        testTags = entries.map { "search_tab_${it.name}" },
        maxLines = 2,
    )
}

@Composable
internal fun SearchScreenSuggestions(
    suggestItems: List<SearchSuggestItem>,
    onSelect: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_suggest_list"),
        contentPadding = PaddingValues(horizontal = AppDimens.PageHorizontalPadding, vertical = AppDimens.Space4),
    ) {
        // 响应可能包含重复建议词，以索引区分 key。
        itemsIndexed(suggestItems, key = { index, item -> "$index:${item.query}" }) { _, item ->
            SearchQueryRow(
                query = item.query,
                onClick = { onSelect(item.query) },
                modifier = Modifier.testTag("search_suggest_${item.query}"),
            ) {
                if (item.iconUrl.isNotEmpty()) {
                    AsyncImage(
                        model = item.iconUrl,
                        contentDescription = item.label,
                        modifier = Modifier.widthIn(max = AppDimens.Space64).height(AppDimens.Space14),
                    )
                }
            }
        }
    }
}

@Composable
internal fun SearchQueryRow(
    query: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit = {
        AppIcon(
            Icons.Default.Search,
            contentDescription = null,
            tint = LocalAppSkinTokens.current.onSurfaceVariantActions,
            modifier = Modifier.size(AppDimens.IconSizeCompact),
        )
    },
    trailing: @Composable () -> Unit = {},
) {
    val skin = LocalAppSkinTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AppDimens.TouchTarget)
                .padding(horizontal = AppDimens.Space4, vertical = AppDimens.Space4),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.Space12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(AppDimens.IconSizeMedium), contentAlignment = Alignment.Center) { leading() }
            Text(
                text = query,
                modifier = Modifier.weight(1f),
                style = skin.main,
                color = skin.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            trailing()
        }
        HorizontalDivider(
            thickness = AppDimens.Hairline,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}
