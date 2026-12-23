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

package com.github.qxy0happy.zhihuplusnext.navigation

import androidx.compose.foundation.layout.PaddingValues
import com.github.qxy0happy.zhihuplusnext.ui.ArticleEntry
import com.github.qxy0happy.zhihuplusnext.ui.CollectionContentScreen
import com.github.qxy0happy.zhihuplusnext.ui.CollectionScreen
import com.github.qxy0happy.zhihuplusnext.ui.PeopleScreen
import com.github.qxy0happy.zhihuplusnext.ui.PinScreen
import com.github.qxy0happy.zhihuplusnext.ui.QuestionScreen
import com.github.qxy0happy.zhihuplusnext.ui.TopicScreen
import com.github.qxy0happy.zhihuplusnext.ui.WriteAnswerChooserScreen
import com.github.qxy0happy.zhihuplusnext.ui.WriteAnswerScreen
import com.github.qxy0happy.zhihuplusnext.ui.WriteArticleScreen
import com.github.qxy0happy.zhihuplusnext.ui.WritePinScreen
import com.github.qxy0happy.zhihuplusnext.ui.WriteQuestionScreen
import com.github.qxy0happy.zhihuplusnext.ui.components.ReadingPageTurnKeyboardScope
import com.github.qxy0happy.zhihuplusnext.ui.components.WebPageScreen
import com.github.qxy0happy.zhihuplusnext.ui.navigation.AppNavEntryBuilder
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection

fun AppNavEntryBuilder.contentMainEntries(
    swipeBack: NavSwipeDirection,
) {
    webPageEntry()
    entry<Question>(swipeDismiss = swipeBack) { question ->
        QuestionScreen(question)
    }
    entry<Topic>(swipeDismiss = swipeBack) { topic ->
        TopicScreen(topic)
    }
    entry<WriteAnswerChooser>(swipeDismiss = swipeBack) { args ->
        WriteAnswerChooserScreen(args)
    }
    entry<WriteAnswer>(swipeDismiss = swipeBack) { args ->
        WriteAnswerScreen(args)
    }
    entry<WritePin>(swipeDismiss = swipeBack) { args ->
        WritePinScreen(args)
    }
    entry<WriteQuestion>(swipeDismiss = swipeBack) {
        WriteQuestionScreen(WriteQuestion)
    }
    entry<WriteArticle>(swipeDismiss = swipeBack) {
        WriteArticleScreen(WriteArticle)
    }
    entry<Article>(swipeDismiss = swipeBack) { article -> ArticleEntry(article) }
}

fun AppNavEntryBuilder.contentBrowseEntries(
    innerPadding: PaddingValues,
    swipeBack: NavSwipeDirection,
) {
    entry<Collections>(swipeDismiss = swipeBack) { data ->
        CollectionScreen(
            urlToken = data.userToken,
            contentPadding = innerPadding,
        )
    }
    entry<CollectionContent>(swipeDismiss = swipeBack) { content ->
        CollectionContentScreen(content.collectionId)
    }
    entry<Person>(swipeDismiss = swipeBack) { person ->
        PeopleScreen(person)
    }
    entry<Pin>(swipeDismiss = swipeBack) { pin ->
        // 翻页目标仅在正文加载后注册，浮层打开时由全局浮层状态抑制；此处只标记该路由接受键盘翻页。
        ReadingPageTurnKeyboardScope(enabled = true) {
            PinScreen(pin)
        }
    }
}

private fun AppNavEntryBuilder.webPageEntry() {
    entry<WebPage>(swipeDismiss = NavSwipeDirection.None) { page ->
        val navigator = LocalNavigator.current
        WebPageScreen(page.url, onClose = navigator.onNavigateBack) { _, destination -> navigator.onReplace(destination) }
    }
}
