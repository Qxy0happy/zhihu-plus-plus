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

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import com.github.qxy0happy.zhihuplusnext.i18n.APP_LANGUAGE_KEY
import com.github.qxy0happy.zhihuplusnext.i18n.PlatformStrings
import com.github.qxy0happy.zhihuplusnext.i18n.SettingsStrings
import com.github.qxy0happy.zhihuplusnext.navigation.LocalNavigator
import com.github.qxy0happy.zhihuplusnext.runtime.platform.rememberSettingsStore
import com.github.qxy0happy.zhihuplusnext.runtime.platform.rememberUserMessageSink
import com.github.qxy0happy.zhihuplusnext.theme.AMOLED_THEME_PREFERENCE_KEY
import com.github.qxy0happy.zhihuplusnext.theme.LocalAppTheme
import com.github.qxy0happy.zhihuplusnext.theme.ThemeMode
import com.github.qxy0happy.zhihuplusnext.ui.LocalSharedMainNavigationBarAvailable
import com.github.qxy0happy.zhihuplusnext.ui.components.AppDimens
import com.github.qxy0happy.zhihuplusnext.ui.components.AppSegmentedControl
import com.github.qxy0happy.zhihuplusnext.ui.components.AppSettingsPage
import com.github.qxy0happy.zhihuplusnext.ui.components.AppSlider
import com.github.qxy0happy.zhihuplusnext.ui.components.ColorPickerDialog
import com.github.qxy0happy.zhihuplusnext.ui.components.SettingItem
import com.github.qxy0happy.zhihuplusnext.ui.components.SettingItemGroup
import com.github.qxy0happy.zhihuplusnext.ui.components.SettingItemSelect
import com.github.qxy0happy.zhihuplusnext.ui.components.SettingItemWithSwitch
import com.github.qxy0happy.zhihuplusnext.ui.rememberSetting
import kotlin.math.roundToInt

const val APPEARANCE_SETTINGS_BACK_BUTTON_TAG = "appearance_settings_back_button"

const val PREF_VOLUME_KEY_PAGE_TURN = "volumeKeyPageTurn"
const val APPEARANCE_SETTINGS_SCROLL_TAG = "appearanceSettings.scroll"
const val APPEARANCE_SETTINGS_START_DESTINATION_TAG = "appearanceSettings.startDestination"
const val APPEARANCE_SETTINGS_ANSWER_DOUBLE_TAP_TAG = "appearanceSettings.answerDoubleTap"
const val APPEARANCE_SETTINGS_ANSWER_SWITCH_SENSITIVITY_TAG = "appearanceSettings.answerSwitchSensitivity"
const val APPEARANCE_SETTINGS_USE_WEBVIEW_TAG = "appearanceSettings.useWebView"
const val APPEARANCE_SETTINGS_WEBVIEW_FONT_TAG = "appearanceSettings.webViewFont"
const val APPEARANCE_SETTINGS_WEBVIEW_OPTIONS_TAG = "appearanceSettings.webViewOptions"
const val APPEARANCE_SETTINGS_BOTTOM_BAR_SECTION_KEY = "appearanceSettings.bottomBarSection"
const val APPEARANCE_SETTINGS_LANDSCAPE_LIST_DETAIL_TAG = "appearanceSettings.landscapeListDetail"

const val APPEARANCE_SETTINGS_BROWSER_COLOR_KEY = "browserToolbarColor"

internal val contentFontSizeLevels = (50..120 step 5) + (130..200 step 10)

private const val BROWSER_TOOLBAR_COLOR_PREFERENCE_KEY = "luotianyi_color"
private const val DEFAULT_BROWSER_TOOLBAR_COLOR = 0xFF66CCFF.toInt()

/** 退出时只重新读取主壳偏好，不重建返回栈或已加载页面。 */
@Composable
fun AppearanceSettingsScreen(
    setting: String?,
    onExit: () -> Unit,
) {
    val requestedKey = setting.orEmpty()
    val settings = rememberSettingsStore()
    val userMessages = rememberUserMessageSink()

    val sharedNavigationAvailable = LocalSharedMainNavigationBarAvailable.current
    val currentThemeMode = LocalAppTheme.current.snapshot.themeMode
    val highlightedKey = requestedKey

    var browserColorPickerVisible by remember { mutableStateOf(false) }
    var browserColorArgb by rememberSetting(settings, BROWSER_TOOLBAR_COLOR_PREFERENCE_KEY, DEFAULT_BROWSER_TOOLBAR_COLOR)

    DisposableEffect(Unit) {
        onDispose {
            onExit()
        }
    }

    AppSettingsPage(
        title = SettingsStrings.appearance,
        onBack = LocalNavigator.current.onNavigateBack,
        backTag = APPEARANCE_SETTINGS_BACK_BUTTON_TAG,
        highlightedKey = highlightedKey,
        scrollTag = APPEARANCE_SETTINGS_SCROLL_TAG,
        overlays = {
            if (browserColorPickerVisible) {
                ColorPickerDialog(
                    title = SettingsStrings.browserColorPicker,
                    initialColor = Color(browserColorArgb),
                    onDismiss = { browserColorPickerVisible = false },
                    onColorSelected = { color ->
                        browserColorArgb = color.toArgb()
                        browserColorPickerVisible = false
                        userMessages.showShortMessage(SettingsStrings.browserColorSaved)
                    },
                )
            }
        },
    ) {
        SettingItemGroup(title = SettingsStrings.theme) {
            val themeModes = listOf(
                ThemeMode.SYSTEM to SettingsStrings.themeAutomatic,
                ThemeMode.LIGHT to SettingsStrings.themeLight,
                ThemeMode.DARK to SettingsStrings.themeDark,
            )

            fun selectThemeMode(index: Int) {
                val (mode, label) = themeModes[index]
                settings.putString("themeMode", mode.name)
                userMessages.showShortMessage(SettingsStrings.selectionChanged(label))
            }

            SettingItem(
                title = { Text(SettingsStrings.themeMode) },
                settingKey = "nightMode",
                bottomAction = {
                    AppSegmentedControl(
                        options = themeModes.map { it.second },
                        selectedIndex = themeModes.indexOfFirst { it.first == currentThemeMode },
                        onSelect = ::selectThemeMode,
                        modifier = Modifier
                            .padding(top = AppDimens.Space8)
                            .fillMaxWidth()
                            .testTag("appearance_theme_mode_select"),
                    )
                },
            )

            var appLanguage by rememberSetting(settings, APP_LANGUAGE_KEY, "system")
            val languageValues = listOf("system", "zh", "en")
            SettingItemSelect(
                title = { Text(SettingsStrings.appLanguage) },
                options = listOf(SettingsStrings.systemDefault, "简体中文", "English"),
                selectedIndex = languageValues.indexOf(appLanguage).coerceAtLeast(0),
                onSelect = { appLanguage = languageValues[it] },
                settingKey = APP_LANGUAGE_KEY,
                modifier = Modifier.testTag("appearanceSettings.appLanguage"),
            )

            val amoledAvailable = currentThemeMode != ThemeMode.LIGHT
            SettingItemWithSwitch(
                title = { Text(SettingsStrings.amoledBlack) },
                description = {
                    Text(if (amoledAvailable) SettingsStrings.amoledDescription else SettingsStrings.darkModeOnly)
                },
                checked = LocalAppTheme.current.snapshot.amoledTheme,
                onCheckedChange = { enabled -> settings.putBoolean(AMOLED_THEME_PREFERENCE_KEY, enabled) },
                enabled = amoledAvailable,
                settingKey = AMOLED_THEME_PREFERENCE_KEY,
            )

            SettingItem(
                title = { Text(SettingsStrings.openBrowserThemeColor) },
                description = { Text(SettingsStrings.browserToolbarColorDescription) },
                onClick = { browserColorPickerVisible = true },
                endAction = { ColorSwatch(Color(browserColorArgb), MaterialTheme.colorScheme.outlineVariant) },
                settingKey = APPEARANCE_SETTINGS_BROWSER_COLOR_KEY,
            )
        }

        SettingItemGroup(title = SettingsStrings.listSection) {
            var feedCardStyle by rememberSetting(settings, FEED_CARD_STYLE_PREFERENCE_KEY, "card")
            SettingItemSelect(
                title = { Text(SettingsStrings.feedCardStyle) },
                description = { Text(SettingsStrings.feedCardStyleDescription) },
                options = listOf(SettingsStrings.cardStyle, SettingsStrings.dividerStyle),
                selectedIndex = if (feedCardStyle == "divider") 1 else 0,
                onSelect = { feedCardStyle = if (it == 1) "divider" else "card" },
                settingKey = FEED_CARD_STYLE_PREFERENCE_KEY,
                modifier = Modifier.testTag("appearanceSettings.feedCardStyle"),
            )
        }

        SettingItemGroup(title = SettingsStrings.floatingControls) {
            var floatingBottomBar by rememberSetting(settings, FLOATING_BOTTOM_BAR_PREFERENCE_KEY, false)
            SettingItemWithSwitch(
                title = { Text(SettingsStrings.floatingBottomBar) },
                description = { Text(if (sharedNavigationAvailable) SettingsStrings.floatingBottomBarDescription else PlatformStrings.sharedNavigationOnly) },
                checked = floatingBottomBar && sharedNavigationAvailable,
                enabled = sharedNavigationAvailable,
                onCheckedChange = { floatingBottomBar = it },
                settingKey = FLOATING_BOTTOM_BAR_PREFERENCE_KEY,
            )

            var fabOpacity by rememberSetting(settings, PREF_FAB_OPACITY, DEFAULT_FAB_OPACITY)
            SettingItem(
                title = { Text(SettingsStrings.floatingButtonOpacity) },
                description = { Text(SettingsStrings.floatingButtonOpacityDescription(fabOpacity)) },
                settingKey = PREF_FAB_OPACITY,
                bottomAction = {
                    val slider = rememberSliderState(value = fabOpacity.toFloat(), steps = 17, trackRange = 10f..100f)
                    slider.value = fabOpacity.toFloat()
                    AppSlider(
                        state = slider,
                        onValueChange = { fabOpacity = (it / 5).roundToInt() * 5 },
                        modifier = Modifier.fillMaxWidth().padding(top = AppDimens.Space8),
                    )
                },
            )

            var fabSize by rememberSetting(settings, PREF_FAB_SIZE, DEFAULT_FAB_SIZE)
            val fabSizePercent = fabSize.coerceIn(70, 150)
            SettingItem(
                title = { Text(SettingsStrings.floatingButtonSize) },
                description = { Text(SettingsStrings.floatingButtonSizeDescription(fabSizePercent)) },
                settingKey = PREF_FAB_SIZE,
                modifier = Modifier.testTag("appearanceSettings.fabSize"),
                bottomAction = {
                    val slider = rememberSliderState(value = fabSizePercent.toFloat(), steps = 7, trackRange = 70f..150f)
                    slider.value = fabSizePercent.toFloat()
                    AppSlider(
                        state = slider,
                        onValueChange = { fabSize = ((it / 10).roundToInt() * 10).coerceIn(70, 150) },
                        modifier = Modifier.fillMaxWidth().padding(top = AppDimens.Space8).testTag("appearanceSettings.fabSize.slider"),
                    )
                },
            )
        }
    }
}

@Composable
private fun ColorSwatch(color: Color, borderColor: Color) {
    Box(
        modifier = Modifier
            .size(AppDimens.IconSizeLarge)
            .clip(CircleShape)
            .background(color)
            .border(AppDimens.DividerThickness, borderColor, CircleShape),
    )
}
