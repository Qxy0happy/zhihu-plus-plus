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

package com.github.zly2006.zhihu.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 阅读页隐藏系统状态栏期间仍保留原高度的系统栏 inset；底部导航/手势和水平 cutout 保持原值。
 * 非 Android 平台没有该显隐行为，与普通 systemBars 相同。
 */
@Composable
expect fun appStableSystemBars(): WindowInsets

/** 与 M3 Scaffold 默认值一致，但顶部状态栏使用忽略可见性的高度。 */
@Composable
fun appStableScaffoldWindowInsets(): WindowInsets =
    appStableSystemBars().union(WindowInsets.displayCutout)

/** 与 M3 TopAppBar 默认值一致，但顶部状态栏使用忽略可见性的高度。 */
@Composable
fun appStableTopBarWindowInsets(): WindowInsets =
    appStableSystemBars().union(WindowInsets.displayCutout).only(
        WindowInsetsSides.Horizontal + WindowInsetsSides.Top,
    )

/** 与 safeDrawing 一致，但顶部状态栏使用忽略可见性的高度；其余边保持系统原值。 */
@Composable
fun appStableSafeDrawingWindowInsets(): WindowInsets =
    appStableSystemBars().union(WindowInsets.ime).union(WindowInsets.displayCutout)

/** 供全屏悬浮控件使用：隐藏状态栏时顶部避让不收缩，底部与水平安全区保持原行为。 */
@Composable
fun Modifier.appStableSafeDrawingPadding(): Modifier =
    windowInsetsPadding(appStableSafeDrawingWindowInsets())

/** 只避让顶部状态栏，并在隐藏期间保持原高度。 */
@Composable
fun Modifier.appStableStatusBarsPadding(): Modifier =
    windowInsetsPadding(appStableSystemBars().only(WindowInsetsSides.Top))
