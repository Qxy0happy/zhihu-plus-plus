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

import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.attributes.Attribute

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    id("zhihu.android-kmp-library")
    alias(libs.plugins.kotlin.plugin.serialization)
    alias(libs.plugins.android.kmp.library)
    id("zhihu.formatting")
}

kotlin {
    android {
        namespace = "com.github.zly2006.zhihu.domain"
        androidResources {
            enable = false
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":shared-storage-api"))
            api(project(":shared-core"))
            api(libs.jb.compose.runtime)
            api(libs.jetbrains.lifecycle.viewmodel.core)
            implementation(libs.atomicfu)
            implementation(libs.jb.compose.ui)
            implementation(libs.jb.compose.components.resources)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ksoup)
            api(libs.markdown.parser)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.io.core)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.lifecycle.livedata.ktx)
            implementation(libs.jetbrains.lifecycle.common)
            implementation(libs.androidx.webkit)
            implementation(libs.zxing.core)
            implementation(libs.ktor.client.android)
        }
        findByName("androidHostTest")?.dependencies {
            implementation(kotlin("test"))
        }
    }
}

// Gradle 过渡期 jvm 适配层复用 src@android，需要 Android 外部依赖解析后的 classes.jar。
val transitionAndroidClasspath =
    configurations.named("androidCompileClasspath").map { classpath ->
        val incoming = classpath.incoming
        val androidClasses =
            incoming.artifactView {
                componentFilter { it is ModuleComponentIdentifier }
                attributes {
                    attribute(Attribute.of("artifactType", String::class.java), "android-classes-jar")
                }
            }
        androidClasses.files
    }
dependencies {
    add("jvmMainCompileOnly", files(transitionAndroidClasspath))
    add("jvmMainRuntimeOnly", files(transitionAndroidClasspath))
}

// 未迁移模块的 Gradle jvmTest 仍引用原桌面 helper；仅为过渡期 jvm 变体生成，Toolchain 模块不使用。
val transitionJvmCompatDir = layout.buildDirectory.dir("generated/transitionJvmCompat")
val generateTransitionJvmCompat =
    tasks.register("generateTransitionJvmCompat") {
        val outputDir = transitionJvmCompatDir
        outputs.dir(outputDir)
        doLast {
            val root = outputDir.get().asFile

            fun writeCompat(
                relativePath: String,
                source: String,
            ) {
                root.resolve(relativePath).apply {
                    parentFile.mkdirs()
                    writeText(source.trimIndent() + "\n")
                }
            }
            writeCompat(
                "com/github/zly2006/zhihu/desktop/DesktopInfra.kt",
                """
                package com.github.zly2006.zhihu.desktop

                import com.github.zly2006.zhihu.i18n.DomainStrings
                import java.io.File

                fun desktopZhihuDataDir(): File =
                    File(System.getProperty("user.home"), ".zhihu-plus")

                fun desktopZhihuDataFile(relativePath: String): File =
                    File(desktopZhihuDataDir(), relativePath)

                fun desktopZhihuDownloadsDir(errorMessage: String = DomainStrings.cannotCreateDownloadDirectory): File =
                    File(System.getProperty("user.home"), "Downloads/Zhihu++").also { directory ->
                        if (!directory.exists() && !directory.mkdirs()) {
                            throw IllegalStateException(errorMessage)
                        }
                    }
                """,
            )
            writeCompat(
                "com/github/zly2006/zhihu/platform/DesktopSettingsStore.kt",
                """
                package com.github.zly2006.zhihu.platform

                import com.github.zly2006.zhihu.desktop.desktopZhihuDataFile
                import java.io.File
                import java.nio.ByteBuffer
                import java.nio.channels.FileChannel
                import java.nio.file.Files
                import java.nio.file.LinkOption.NOFOLLOW_LINKS
                import java.nio.file.NoSuchFileException
                import java.nio.file.StandardCopyOption
                import java.nio.file.StandardOpenOption.CREATE
                import java.nio.file.StandardOpenOption.WRITE
                import java.util.Properties

                private val transitionDesktopSettingsOwners = mutableMapOf<File, SettingsStore>()

                fun desktopSettingsStore(relativePath: String = "settings.properties"): SettingsStore = synchronized(transitionDesktopSettingsOwners) {
                    val file = desktopZhihuDataFile(relativePath).canonicalFile
                    transitionDesktopSettingsOwners.getOrPut(file) { TransitionDesktopSettingsStore(file) }
                }

                private class TransitionDesktopSettingsStore(
                    private val file: File,
                ) : FileSettingsStore() {
                    override fun <T> withFileLock(block: () -> T): T {
                        val target = file.toPath()
                        Files.createDirectories(target.parent)
                        return FileChannel.open(target.resolveSibling(file.name + ".lock"), CREATE, WRITE, NOFOLLOW_LINKS).use { channel ->
                            channel.lock(0L, 1L, false).use { block() }
                        }
                    }

                    override fun loadEntries(): Map<String, SettingValue> {
                        val bytes = try {
                            Files.readAllBytes(file.toPath())
                        } catch (_: NoSuchFileException) {
                            return emptyMap()
                        }
                        return SettingsFileCodec.decode(bytes.toString(Charsets.UTF_8)) ?: Properties().run {
                            bytes.inputStream().use(::load)
                            stringPropertyNames().associateWith { decodeLegacySetting(it, getProperty(it)) }
                        }
                    }

                    override fun saveEntries(entries: Map<String, SettingValue>) {
                        val target = file.toPath()
                        val temporary = Files.createTempFile(target.parent, ".settings-", ".tmp")
                        try {
                            FileChannel.open(temporary, WRITE).use { channel ->
                                val buffer = ByteBuffer.wrap(SettingsFileCodec.encode(entries).encodeToByteArray())
                                while (buffer.hasRemaining()) channel.write(buffer)
                                channel.force(true)
                            }
                            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                        } finally {
                            Files.deleteIfExists(temporary)
                        }
                    }
                }
                """,
            )
            writeCompat(
                "com/github/zly2006/zhihu/notification/DesktopNotificationSettingsStore.kt",
                """
                package com.github.zly2006.zhihu.notification

                import com.github.zly2006.zhihu.platform.desktopSettingsStore

                fun desktopNotificationSettingsStore(): NotificationSettingsStore =
                    StoredNotificationSettings(desktopSettingsStore("notification_settings.properties"))
                """,
            )
            writeCompat(
                "com/github/zly2006/zhihu/nlp/TransitionOfflineKeyword.kt",
                """
                package com.github.zly2006.zhihu.nlp

                enum class OfflineKeywordEngine {
                    HANLP,
                    APPLE_NATURAL_LANGUAGE,
                    WEB_INTL_SEGMENTER,
                    UNAVAILABLE,
                }

                val offlineKeywordEngine: OfflineKeywordEngine = OfflineKeywordEngine.UNAVAILABLE

                const val MAX_KEYWORD_INPUT_LENGTH = 16_384

                val offlineKeywordWeightExtractor = KeywordWeightExtractor { text, topN ->
                    if (text.isBlank() || topN <= 0) return@KeywordWeightExtractor emptyList()
                    check(offlineKeywordEngine != OfflineKeywordEngine.UNAVAILABLE) { "KEYWORD_EXTRACTION_UNAVAILABLE" }
                    emptyList()
                }
                """,
            )
        }
    }

val transitionJvmMain = kotlin.sourceSets.findByName("jvmMain")
val transitionJvmKotlin = transitionJvmMain?.kotlin
transitionJvmKotlin?.srcDir(transitionJvmCompatDir)
val compileKotlinJvm = tasks.matching { it.name == "compileKotlinJvm" }
compileKotlinJvm.configureEach { dependsOn(generateTransitionJvmCompat) }
