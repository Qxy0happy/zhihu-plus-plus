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

package com.github.qxy0happy.zhihuplusnext.viewmodel.filter

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.SQLiteDriver
import java.io.File

fun openContentFilterDatabase(context: Context, name: String): ContentFilterDatabase = buildContentFilterDatabase(
    Room.databaseBuilder<RoomContentFilterDatabase>(context.applicationContext, name),
)

/**
 * 以绝对文件路径打开内容过滤数据库，并显式选择驱动。
 * Android 设备经 Context 工厂使用系统 SQLite；主机测试可传入自带的 SQLite 驱动。
 */
fun openContentFilterDatabase(databaseFile: File, driver: SQLiteDriver): ContentFilterDatabase = buildContentFilterDatabase(
    Room.databaseBuilder<RoomContentFilterDatabase>(databaseFile.absolutePath),
    driver,
)
