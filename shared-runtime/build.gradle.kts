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

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    id("zhihu.android-kmp-library")
    alias(libs.plugins.kotlin.plugin.compose)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose)
    id("zhihu.formatting")
}

// 仅供尚未迁移的 Gradle jvm 变体（shared-ui-components/shared-feature-settings jvmTest）过渡使用；
// Toolchain 模块只包含 Android 源集，此实现不进入仓库源码。
val jvmTransitionDirectory = layout.buildDirectory.dir("generated/jvmTransition")
val generateJvmTransition =
    tasks.register("generateJvmTransition") {
        val outputDirectory = jvmTransitionDirectory
        outputs.dir(outputDirectory)
        doLast {
            val root = outputDirectory.get().asFile

            fun write(
                relativePath: String,
                content: String,
            ) {
                val file = root.resolve(relativePath)
                file.parentFile.mkdirs()
                file.writeText(content)
            }
            write(
                "com/github/zly2006/zhihu/runtime/environment/PageEnvironmentCompat.kt",
                """
                package com.github.zly2006.zhihu.runtime.environment

                import androidx.compose.runtime.Composable
                import androidx.compose.runtime.remember
                import com.github.zly2006.zhihu.account.ZhihuAccountClient
                import com.github.zly2006.zhihu.i18n.DomainStrings
                import com.github.zly2006.zhihu.notification.NotificationSettingsStore
                import com.github.zly2006.zhihu.notification.desktopNotificationSettingsStore
                import com.github.zly2006.zhihu.platform.SettingsStore
                import com.github.zly2006.zhihu.platform.UserMessageSink
                import com.github.zly2006.zhihu.platform.desktopSettingsStore
                import com.github.zly2006.zhihu.runtime.account.rememberZhihuAccountStore
                import com.github.zly2006.zhihu.runtime.platform.copyDesktopPlainText
                import com.github.zly2006.zhihu.runtime.platform.rememberSettingsStore
                import com.github.zly2006.zhihu.runtime.platform.rememberUserMessageSink
                import com.github.zly2006.zhihu.viewmodel.NotificationEnvironment
                import com.github.zly2006.zhihu.viewmodel.PageEnvironment
                import com.github.zly2006.zhihu.viewmodel.filter.FilterableContent

                internal class DesktopPageEnvironment(
                    override val notificationSettingsStore: NotificationSettingsStore = desktopNotificationSettingsStore(),
                    accountClient: ZhihuAccountClient,
                    allowGuestAccess: Boolean = false,
                    private val userMessages: UserMessageSink? = null,
                    settings: SettingsStore = desktopSettingsStore(),
                ) : StoredPageEnvironment(accountClient, allowGuestAccess, settings),
                    NotificationEnvironment {
                    override fun showNlpBlockedMessage(blocked: Collection<FilterableContent>) {
                        if (blocked.isNotEmpty()) userMessages?.showShortMessage(DomainStrings.semanticItemsBlocked(blocked.size, blocked.first().title.take(10)))
                    }

                    override suspend fun setPlainTextClipboard(label: String, text: String) {
                        copyDesktopPlainText(text)
                    }
                }

                @Composable
                actual fun rememberNotificationEnvironment(
                    settingsStore: NotificationSettingsStore,
                ): NotificationEnvironment {
                    val owner = rememberZhihuAccountStore().client
                    return remember(settingsStore, owner) {
                        DesktopPageEnvironment(notificationSettingsStore = settingsStore, accountClient = owner)
                    }
                }

                @Composable
                actual fun rememberPageEnvironment(allowGuestAccess: Boolean): PageEnvironment {
                    val owner = rememberZhihuAccountStore().client
                    val messages = rememberUserMessageSink()
                    val settings = rememberSettingsStore()
                    return remember(allowGuestAccess, owner, messages, settings) {
                        DesktopPageEnvironment(accountClient = owner, allowGuestAccess = allowGuestAccess, userMessages = messages, settings = settings)
                    }
                }
                """.trimIndent() + "\n",
            )
            write(
                "com/github/zly2006/zhihu/runtime/platform/AppBuildInfoCompat.kt",
                """
                package com.github.zly2006.zhihu.runtime.platform

                import androidx.compose.runtime.Composable

                fun desktopVersionName(): String =
                    System.getProperty("zhihu.version")?.takeIf { it.isNotBlank() } ?: "0.0.0"

                @Composable
                actual fun rememberHomeIsDebuggable(): Boolean = true

                @Composable
                actual fun rememberAppVersionInfo(): String = desktopVersionName()
                """.trimIndent() + "\n",
            )
            write(
                "com/github/zly2006/zhihu/runtime/platform/DesktopSystemActions.kt",
                """
                package com.github.zly2006.zhihu.runtime.platform

                import java.awt.Desktop
                import java.awt.Toolkit
                import java.awt.datatransfer.StringSelection
                import java.net.URI

                fun openDesktopExternalUrl(url: String): Boolean = runCatching {
                    if (!Desktop.isDesktopSupported()) {
                        return@runCatching false
                    }
                    Desktop.getDesktop().browse(URI(url))
                    true
                }.getOrDefault(false)

                fun copyDesktopPlainText(text: String) =
                    Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
                """.trimIndent() + "\n",
            )
            write(
                "com/github/zly2006/zhihu/runtime/platform/FilePickerCompat.kt",
                """
                package com.github.zly2006.zhihu.runtime.platform

                import androidx.compose.runtime.Composable
                import kotlinx.io.RawSource

                @Composable
                internal actual fun rememberFilePicker(
                    title: String,
                    mimeTypes: List<String>,
                    extensions: List<String>,
                    maxBytes: Int?,
                    onPicked: (suspend () -> Pair<String, RawSource>) -> Unit,
                ): () -> Unit = {}
                """.trimIndent() + "\n",
            )
            write(
                "com/github/zly2006/zhihu/runtime/platform/SettingsCompositionCompat.kt",
                """
                package com.github.zly2006.zhihu.runtime.platform

                import androidx.compose.runtime.Composable
                import androidx.compose.runtime.remember
                import com.github.zly2006.zhihu.notification.NotificationSettingsStore
                import com.github.zly2006.zhihu.notification.desktopNotificationSettingsStore
                import com.github.zly2006.zhihu.platform.SettingsStore
                import com.github.zly2006.zhihu.platform.desktopSettingsStore

                @Composable
                actual fun rememberSettingsStore(): SettingsStore = remember { desktopSettingsStore() }

                @Composable
                actual fun rememberNotificationSettingsStore(): NotificationSettingsStore = remember { desktopNotificationSettingsStore() }
                """.trimIndent() + "\n",
            )
            write(
                "com/github/zly2006/zhihu/runtime/platform/WindowUserMessagesCompat.kt",
                """
                package com.github.zly2006.zhihu.runtime.platform

                import androidx.compose.runtime.Composable
                import com.github.zly2006.zhihu.platform.RetainedUserMessageSink
                import com.github.zly2006.zhihu.platform.UserMessageSink

                @Composable
                actual fun rememberUserMessageSink(): UserMessageSink = LocalWindowUserMessages.current

                @Composable
                actual fun rememberRetainedUserMessageSinkFactory(): () -> RetainedUserMessageSink = ::WindowBoundUserMessageSink
                """.trimIndent() + "\n",
            )
            write(
                "com/github/zly2006/zhihu/runtime/storage/filter/DatabaseRuntimeCompat.kt",
                """
                package com.github.zly2006.zhihu.runtime.storage.filter

                import com.github.zly2006.zhihu.viewmodel.filter.ContentFilterDatabase
                import com.github.zly2006.zhihu.viewmodel.filter.openContentFilterDatabase
                import java.io.File

                fun desktopContentFilterDatabaseFile(): File = File(File(System.getProperty("user.home"), ".zhihu-plus"), "content-filter.db")

                private val database: ContentFilterDatabase by lazy {
                    openContentFilterDatabase(desktopContentFilterDatabaseFile().also { it.parentFile?.mkdirs() })
                }

                actual fun getContentFilterDatabase(): ContentFilterDatabase = database
                """.trimIndent() + "\n",
            )
            write(
                "com/github/zly2006/zhihu/runtime/storage/local/DatabaseRuntimeCompat.kt",
                """
                package com.github.zly2006.zhihu.runtime.storage.local

                import com.github.zly2006.zhihu.viewmodel.local.LocalContentDatabase
                import com.github.zly2006.zhihu.viewmodel.local.openLocalContentDatabase
                import java.io.File

                private val database: LocalContentDatabase by localContentDatabase {
                    openLocalContentDatabase(File(File(System.getProperty("user.home"), ".zhihu-plus"), "local-content.db").also { it.parentFile?.mkdirs() })
                }

                actual fun getLocalContentDatabase(): LocalContentDatabase = database
                """.trimIndent() + "\n",
            )
        }
    }

kotlin {
    android { namespace = "com.github.zly2006.zhihu.runtime" }
    sourceSets {
        commonMain.dependencies {
            api(project(":shared-domain"))
            implementation(project(":shared-local-db"))
            api(libs.jb.compose.runtime)
            implementation(libs.atomicfu)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.io.core)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        androidMain.dependencies {
            implementation(libs.jb.compose.ui)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
        }
        val jvmMain = findByName("jvmMain") ?: error("Gradle transition convention must register jvmMain")
        jvmMain.kotlin.setSrcDirs(emptyList<Any>())
        jvmMain.kotlin.srcDir(jvmTransitionDirectory)
    }
}

tasks.matching { it.name == "compileKotlinJvm" }.configureEach { dependsOn(generateJvmTransition) }
