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

package com.github.qxy0happy.zhihuplusnext.ui.subscreens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.github.qxy0happy.zhihuplusnext.i18n.ReaderStrings
import com.github.qxy0happy.zhihuplusnext.util.DisplayFailure
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException

@Composable
actual fun rememberLicenseManifestReader(): suspend () -> String {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        {
            withContext(Dispatchers.IO) {
                // 清单属于 app 变体资源，此模块没有其 R 类，直接从 APK assets 读取。
                try {
                    context.assets
                        .open("aboutlibraries.json")
                        .bufferedReader()
                        .use { it.readText() }
                } catch (error: FileNotFoundException) {
                    throw DisplayFailure(LICENSE_MANIFEST_MISSING_MESSAGE) { ReaderStrings.licenseManifestMissing }
                }
            }
        }
    }
}
