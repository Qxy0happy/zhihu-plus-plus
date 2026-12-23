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

package com.github.qxy0happy.zhihuplusnext.runtime.platform

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Properties

@Composable
actual fun rememberAppVersionInfo(): String {
    val context = LocalContext.current
    return remember(context) { context.zhihuVersionInfo() }
}

private fun Context.zhihuVersionInfo(): String {
    val properties = runCatching {
        assets.open("zhihu-build-info.properties").use { input ->
            Properties().apply { load(input) }
        }
    }.getOrNull()
    val versionName = properties
        ?.getProperty("versionName")
        ?.takeIf { it.isNotBlank() }
        ?: runCatching {
            packageManager.getPackageInfo(packageName, 0).versionName
        }.getOrNull()
        ?: "unknown"
    val buildType = if ((applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0) "debug" else "release"
    val gitHash = properties
        ?.getProperty("gitHash")
        ?.takeIf { it.isNotBlank() }
        ?: "unknown"
    return "$versionName $buildType, $gitHash"
}

@Composable
actual fun rememberHomeIsDebuggable(): Boolean {
    val context = LocalContext.current
    return (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
}
