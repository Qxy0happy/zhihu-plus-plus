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

package com.github.qxy0happy.zhihuplusnext.ui.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.github.qxy0happy.zhihuplusnext.navigation.LocalNavigator
import com.github.qxy0happy.zhihuplusnext.navigation.WebPage
import com.github.qxy0happy.zhihuplusnext.platform.ExternalUrlOpener
import com.github.qxy0happy.zhihuplusnext.platform.PlainTextClipboard
import com.github.qxy0happy.zhihuplusnext.platform.SystemUrlOpener
import com.github.qxy0happy.zhihuplusnext.platform.WebViewUrlOpener
import com.github.qxy0happy.zhihuplusnext.platform.ZhihuWebUrlOpener

@Composable
expect fun rememberExternalUrlOpener(): ExternalUrlOpener

@Composable
fun rememberWebViewUrlOpener(): WebViewUrlOpener {
    val navigate = LocalNavigator.current.onNavigate
    return remember(navigate) { WebViewUrlOpener { navigate(WebPage(it)) } }
}

@Composable
expect fun rememberSystemUrlOpener(): SystemUrlOpener

@Composable
expect fun rememberZhihuWebUrlOpener(): ZhihuWebUrlOpener

@Composable
expect fun rememberPlainTextClipboard(): PlainTextClipboard
