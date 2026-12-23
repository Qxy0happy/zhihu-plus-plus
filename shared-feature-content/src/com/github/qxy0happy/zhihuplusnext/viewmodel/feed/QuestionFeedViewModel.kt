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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.github.qxy0happy.zhihuplusnext.data.DataHolder
import com.github.qxy0happy.zhihuplusnext.data.Feed
import com.github.qxy0happy.zhihuplusnext.data.FeedDisplayItem
import com.github.qxy0happy.zhihuplusnext.data.ZhihuPaging
import com.github.qxy0happy.zhihuplusnext.data.decodeQuestionContentDetail
import com.github.qxy0happy.zhihuplusnext.data.navDestination
import com.github.qxy0happy.zhihuplusnext.data.target
import com.github.qxy0happy.zhihuplusnext.i18n.ContentStrings
import com.github.qxy0happy.zhihuplusnext.navigation.Article
import com.github.qxy0happy.zhihuplusnext.navigation.ArticleType
import com.github.qxy0happy.zhihuplusnext.navigation.Question
import com.github.qxy0happy.zhihuplusnext.navigation.QuestionAnswerNavigator
import com.github.qxy0happy.zhihuplusnext.navigation.zhihuQuestionFeedsUrl
import com.github.qxy0happy.zhihuplusnext.util.formatRelativeTime
import com.github.qxy0happy.zhihuplusnext.util.raiseForStatus
import com.github.qxy0happy.zhihuplusnext.viewmodel.ContentLoadEnvironment
import com.github.qxy0happy.zhihuplusnext.viewmodel.FeedDisplaySettings
import com.github.qxy0happy.zhihuplusnext.viewmodel.PaginationEnvironment
import com.github.qxy0happy.zhihuplusnext.viewmodel.ZhihuApiEnvironment
import com.github.qxy0happy.zhihuplusnext.viewmodel.addReadHistory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject

open class QuestionFeedViewModel(
    private val questionId: Long,
) : RemoteFeedViewModel() {
    override val previewBeforeFiltering: Boolean get() = true

    var sortOrder by mutableStateOf("default")
        private set
    private val fetchedPageUrls = mutableSetOf<String>()

    override fun resetForRefresh() {
        super.resetForRefresh()
        fetchedPageUrls.clear()
    }

    override fun preparePageMetadata(json: JsonObject): () -> Unit = {
        if (!hasNextPage || lastPaging?.next?.replace("http://", "https://") in fetchedPageUrls) {
            lastPaging = lastPaging?.copy(isEnd = true, next = "") ?: ZhihuPaging(isEnd = true, next = "")
        }
    }

    /** 保留问题详情以维持返回时的题头高度，避免列表恢复偏移落到后续回答。 */
    var questionDetail by mutableStateOf<DataHolder.Question?>(null)

    var isQuestionDetailLoading by mutableStateOf(false)
        private set
    var questionDetailError by mutableStateOf<String?>(null)
        private set
    private var detailLoadJob: Job? = null
    private var detailLoadGeneration = 0

    override fun onCleared() {
        detailLoadGeneration++
        detailLoadJob?.cancel()
        super.onCleared()
    }

    suspend fun loadQuestionDetail(environment: ContentLoadEnvironment, question: Question) {
        if (isQuestionDetailLoading) return
        val generation = ++detailLoadGeneration
        val client = environment.httpClient()
        detailLoadJob = currentCoroutineContext()[Job]
        isQuestionDetailLoading = true
        questionDetailError = null
        try {
            environment.addReadHistory(questionId.toString(), "question")
            currentCoroutineContext().ensureActive()
            if (generation != detailLoadGeneration || environment.httpClient() !== client) {
                throw CancellationException("加载已失效")
            }
            val include =
                "read_count,visit_count,answer_count,voteup_count,comment_count,follower_count,detail,excerpt,author,relationship.is_following,topics"
            val jsonObject = environment.fetchJson("https://www.zhihu.com/api/v4/questions/$questionId", include)
                ?: error(ContentStrings.questionDetailEmpty)
            val loadedQuestion = decodeQuestionContentDetail(jsonObject)
            currentCoroutineContext().ensureActive()
            if (generation != detailLoadGeneration || environment.httpClient() !== client) {
                throw CancellationException("加载已失效")
            }
            environment.recordContentOpenEvent(destination = question, questionId = questionId)
            currentCoroutineContext().ensureActive()
            if (generation != detailLoadGeneration || environment.httpClient() !== client) {
                throw CancellationException("加载已失效")
            }
            questionDetail = loadedQuestion
            environment.recordHistoryVisit(Question(questionId, loadedQuestion.title))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (generation == detailLoadGeneration && environment.httpClient() === client) {
                questionDetailError = error.message?.takeIf(String::isNotBlank) ?: ContentStrings.questionDetailLoadFailed
            }
        } finally {
            if (generation == detailLoadGeneration) {
                isQuestionDetailLoading = false
                detailLoadJob = null
            }
        }
    }

    override val initialUrl: String
        get() = zhihuQuestionFeedsUrl(questionId, limit = 20, order = sortOrder)

    fun updateSortOrder(order: String) {
        if (sortOrder != order) {
            sortOrder = order
        }
    }

    override fun createDisplayItem(settings: FeedDisplaySettings, feed: Feed): FeedDisplayItem {
        val item = super.createDisplayItem(settings, feed)
        val target = feed.target
        if (target is Feed.AnswerTarget) {
            return item.copy(
                authorName = target.author?.name ?: ContentStrings.unknownAuthor,
                avatarSrc = target.author?.avatarUrl,
                summary = item.summary.takeIf { target.excerpt != null },
                // 旧 API 或广告数据可能缺少回答时间。
                details = if (target.createdTime > 0) {
                    "${target.detailsText} · ${formatRelativeTime(target.createdTime)}"
                } else {
                    target.detailsText
                },
                title = "",
            )
        }
        return item
    }

    fun createAnswerNavigatorFor(
        item: FeedDisplayItem,
        environment: ContentLoadEnvironment,
    ): QuestionAnswerNavigator? {
        val destination = item.navDestination as? Article ?: return null
        if (destination.type != ArticleType.Answer) return null
        val index = displayItems.indexOfFirst { it.stableKey == item.stableKey }
        if (index < 0) return null
        return QuestionAnswerNavigator(
            questionId = questionId,
            initialNextAnswers = displayItems
                .drop(index + 1)
                .mapNotNull { it.navDestination as? Article },
            initialPreviousAnswers = displayItems
                .take(index)
                .asReversed()
                .mapNotNull { it.navDestination as? Article },
            // 候选尚未提交 next；导航从当前页续取并去重，不能把它误判为末页。
            initialNextUrl = if (previewDisplayItems?.isNotEmpty() == true) resolvePageUrl() else lastPaging?.next.orEmpty(),
            order = sortOrder,
            environment = environment,
            displaySettings = environment::feedDisplaySettings,
            readOpenedAnswerIds = environment::openedAnswerIds,
        )
    }

    suspend fun followQuestion(environment: ZhihuApiEnvironment, follow: Boolean) {
        check(environment.isLoggedIn) { ContentStrings.followQuestionLoginRequired }
        val url = "https://www.zhihu.com/api/v4/questions/$questionId/followers"
        if (follow) {
            environment.post(url).raiseForStatus()
        } else {
            environment.delete(url).raiseForStatus()
        }
    }

    override suspend fun prepareResponse(environment: PaginationEnvironment, data: List<Feed>, rawData: JsonArray): () -> Unit {
        val blockedUserIds = environment.blockedUserIds()
        val filtered = if (blockedUserIds.isEmpty()) {
            data
        } else {
            data.filterNot { feed ->
                val target = feed.target
                target is Feed.AnswerTarget && target.author?.id in blockedUserIds
            }
        }
        val url = resolvePageUrl().replace("http://", "https://")
        val commit = super.prepareResponse(environment, filtered, rawData)
        return {
            commit()
            fetchedPageUrls += url
        }
    }
}
