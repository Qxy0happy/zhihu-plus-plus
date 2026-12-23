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

package com.github.qxy0happy.zhihuplusnext.i18n

import android.content.res.Resources
import java.util.Locale

internal actual fun systemPreferredLanguages(): List<String> =
    runCatching {
        Resources.getSystem().configuration.locales.let { locales ->
            List(locales.size()) { locales[it].toLanguageTag() }
        }
    }.getOrElse {
        // 主机 JVM 测试没有 Android 资源服务；设备正常路径不经过该回退。
        listOf(Locale.getDefault().toLanguageTag())
    }
