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

package com.github.qxy0happy.zhihuplusnext.viewmodel.feed

import com.github.qxy0happy.zhihuplusnext.data.FeedDisplayItem
import com.github.qxy0happy.zhihuplusnext.data.HistoryType
import com.github.qxy0happy.zhihuplusnext.data.LocalHistoryStorage
import com.github.qxy0happy.zhihuplusnext.data.ZhihuPaging
import com.github.qxy0happy.zhihuplusnext.data.navDestination
import com.github.qxy0happy.zhihuplusnext.i18n.DomainStrings
import com.github.qxy0happy.zhihuplusnext.i18n.ReadingStrings
import com.github.qxy0happy.zhihuplusnext.navigation.Article
import com.github.qxy0happy.zhihuplusnext.navigation.Person
import com.github.qxy0happy.zhihuplusnext.navigation.Pin
import com.github.qxy0happy.zhihuplusnext.navigation.Question
import com.github.qxy0happy.zhihuplusnext.navigation.Topic
import com.github.qxy0happy.zhihuplusnext.navigation.Video
import com.github.qxy0happy.zhihuplusnext.viewmodel.PaginationEnvironment
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

class HistoryViewModel(
    private val historyStorage: () -> LocalHistoryStorage,
) : BaseFeedViewModel() {
    private val storage get() = historyStorage()
    private var removing = false

    override fun refresh(environment: PaginationEnvironment) {
        if (!removing) super.refresh(environment)
    }

    override suspend fun fetchFeeds(environment: PaginationEnvironment) {
        val generation = pagingGeneration
        try {
            val entries = storage.read().map { destination ->
                val type = HistoryType.from(destination)
                val title = when (destination) {
                    is Article -> {
                        destination.title
                    }

                    is Question -> {
                        destination.title
                    }

                    is Person -> {
                        destination.name
                    }

                    is Topic -> {
                        destination.name
                    }

                    is Video -> {
                        DomainStrings.videoId(destination.id)
                    }

                    is Pin -> {
                        destination.authorName.takeIf(String::isNotBlank)?.let(ReadingStrings::pinByAuthor)
                            ?: HistoryType.displayName(type)
                    }

                    else -> {
                        HistoryType.displayName(type)
                    }
                }
                FeedDisplayItem(
                    title = title.takeUnless { it.isBlank() || it == "loading..." } ?: HistoryType.displayName(type),
                    summary = when (destination) {
                        is Article -> destination.excerpt
                        is Pin -> destination.excerpt
                        else -> null
                    },
                    details = HistoryType.displayName(type),
                    authorName = when (destination) {
                        is Article -> destination.authorName
                        is Pin -> destination.authorName
                        else -> null
                    },
                    feed = null,
                    destination = destination,
                    historyType = type,
                )
            }
            currentCoroutineContext().ensureActive()
            if (generation != pagingGeneration) return
            replaceDisplayItems(entries)
            lastPaging = ZhihuPaging(isEnd = true, next = "")
            isRefreshPending = false
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (generation == pagingGeneration) errorText = { error.message ?: DomainStrings.historyReadFailed }
        } finally {
            if (generation == pagingGeneration) isLoading = false
        }
    }

    suspend fun removeItems(keys: Set<String>) {
        if (removing) return
        val destinations = displayItems.filter { it.stableKey in keys }.mapNotNullTo(linkedSetOf()) { it.navDestination }
        if (destinations.isEmpty()) return
        resetForRefresh()
        removing = true
        isLoading = true
        try {
            storage.remove(destinations)
            removeDisplayItems { it.stableKey in keys }
        } finally {
            lastPaging = ZhihuPaging(isEnd = true, next = "")
            isRefreshPending = false
            isLoading = false
            removing = false
        }
    }
}
