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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.github.qxy0happy.zhihuplusnext.platform.ImageGalleryOpener
import com.github.qxy0happy.zhihuplusnext.runtime.account.rememberZhihuAccountStore
import com.github.qxy0happy.zhihuplusnext.ui.components.OpenImageDialog

@Composable
internal actual fun rememberPlatformImageGalleryOpener(
    onOpened: () -> Unit,
    onClosed: () -> Unit,
): ImageGalleryOpener {
    val context = LocalContext.current
    val accountClient = rememberZhihuAccountStore().client
    val currentOpened = rememberUpdatedState(onOpened)
    val currentClosed = rememberUpdatedState(onClosed)
    return remember(context, accountClient) {
        object : ImageGalleryOpener {
            override fun invoke(urls: List<String>, initialIndex: Int) {
                OpenImageDialog(
                    context = context,
                    accountClient = accountClient,
                    urls = urls,
                    initialIndex = initialIndex,
                    onOpened = { currentOpened.value() },
                    onClosed = { currentClosed.value() },
                ).show()
            }
        }
    }
}
