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

package com.github.qxy0happy.zhihuplusnext.toolchain.appstrings

import org.jetbrains.amper.plugins.Configurable

@Configurable
interface Settings {
    /** 双语文案目录，相对模块根目录。 */
    val catalogs: String get() = "localization"

    /** 生成 Kotlin 文件的包名，需与模块内 `AppLanguage`、`AppLocale`、`localizedText` 的包一致。 */
    val packageName: String get() = "com.github.qxy0happy.zhihuplusnext.i18n"
}
