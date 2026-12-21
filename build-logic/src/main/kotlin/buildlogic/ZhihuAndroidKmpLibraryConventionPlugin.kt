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

package buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.variant.KotlinMultiplatformAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * 迁移期共享模块的 Gradle 过渡约定：仅注册 Android KMP library 目标，
 * 并把 Kotlin Toolchain 标准目录映射回 Gradle 源集。应用迁走后随 Gradle 一起删除。
 */
@Suppress("UnstableApiUsage")
class ZhihuAndroidKmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val versions = project.extensions.getByType(VersionCatalogsExtension::class.java).named("libs")
        val jvmVersion = versions.findVersion("jvm").get().requiredVersion
        val compileSdk =
            versions
                .findVersion("compileSdk")
                .get()
                .requiredVersion
                .toInt()
        val compileSdkMinor =
            versions
                .findVersion("compileSdkMinor")
                .get()
                .requiredVersion
                .toInt()

        project.tasks.withType(Test::class.java).configureEach { task ->
            // 测试的默认账户和数据库不得落到真实用户目录。
            val home =
                project.layout.buildDirectory
                    .dir("test-home/${task.name}")
                    .get()
                    .asFile
            // 既有界面回归固定中文；语言切换用例显式选择目标语言。
            task.systemProperty("user.language", "zh")
            task.systemProperty("user.country", "CN")
            task.systemProperty("user.home", home.absolutePath)
            task.systemProperty("java.util.prefs.userRoot", home.resolve("prefs").absolutePath)
            task.systemProperty("java.util.prefs.systemRoot", home.resolve("system-prefs").absolutePath)
            task.maxParallelForks = 1
            task.maxHeapSize = "1g"
        }

        project.plugins.withId("org.jetbrains.kotlin.multiplatform") {
            val kmp = project.extensions.getByType(KotlinMultiplatformExtension::class.java)
            kmp.jvmToolchain(jvmVersion.toInt())
            kmp.compilerOptions.freeCompilerArgs.add("-Xexpect-actual-classes")
            project.plugins.withId("com.android.kotlin.multiplatform.library") {
                val androidComponents =
                    project.extensions.getByType(KotlinMultiplatformAndroidComponentsExtension::class.java)
                val androidBootClasspath = project.files(androidComponents.sdkComponents.bootClasspath)
                kmp.targets.withType(KotlinMultiplatformAndroidLibraryTarget::class.java).configureEach { target ->
                    target.compileSdk {
                        version = release(compileSdk) { minorApiLevel = compileSdkMinor }
                    }
                    target.minSdk = 27
                    target.compilerOptions.jvmTarget.set(JvmTarget.fromTarget(jvmVersion))
                    target.withHostTest {}
                }
                // 尚未迁移的共享模块仍声明 jvm 目标并依赖本模块；过渡期保留仅供 Gradle 测试消费的 jvm 变体。
                kmp.jvm()
                kmp.sourceSets.configureEach { sourceSet ->
                    when (sourceSet.name) {
                        "jvmMain" -> {
                            sourceSet.kotlin.srcDir("src@android")
                            sourceSet.dependencies {
                                compileOnly(androidBootClasspath)
                                runtimeOnly(androidBootClasspath)
                            }
                        }

                        else -> {
                            Unit
                        }
                    }
                }
            }
            kmp.sourceSets.configureEach { sourceSet ->
                when (sourceSet.name) {
                    "commonMain" -> {
                        sourceSet.kotlin.srcDir("src")
                        sourceSet.resources.srcDir("resources")
                    }

                    "androidMain" -> {
                        sourceSet.kotlin.srcDir("src@android")
                    }

                    "commonTest" -> {
                        sourceSet.kotlin.srcDir("test")
                    }

                    "androidHostTest" -> {
                        sourceSet.kotlin.srcDir("test@android")
                    }

                    else -> {
                        Unit
                    }
                }
            }
        }
    }
}
