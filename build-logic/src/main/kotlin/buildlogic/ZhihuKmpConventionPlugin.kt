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
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.targets.jvm.KotlinJvmTarget

/** Apple 编译与资源任务只在 Mac 注册；framework 名称沿用各模块的公开契约。 */
fun KotlinMultiplatformExtension.configureAppleTargets(frameworkBaseName: String? = null) {
    if (!System.getProperty("os.name").lowercase().contains("mac")) return
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        if (frameworkBaseName != null) {
            target.binaries.framework {
                baseName = frameworkBaseName
                isStatic = true
            }
        }
    }
    macosArm64()
}

@OptIn(ExperimentalWasmDsl::class)
@Suppress("UnstableApiUsage")
class ZhihuKmpConventionPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val versions = project.extensions.getByType(VersionCatalogsExtension::class.java).named("libs")
        val jvmVersion = versions.findVersion("jvm").get().requiredVersion
        val compileSdk = versions
            .findVersion("compileSdk")
            .get()
            .requiredVersion
            .toInt()
        val compileSdkMinor = versions
            .findVersion("compileSdkMinor")
            .get()
            .requiredVersion
            .toInt()

        project.plugins.withId("org.jetbrains.kotlin.multiplatform") {
            project.extensions.configure(KotlinMultiplatformExtension::class.java) { kmp ->
                kmp.jvmToolchain(jvmVersion.toInt())
                kmp.wasmJs { browser() }
                kmp.compilerOptions.freeCompilerArgs.add("-Xexpect-actual-classes")
                kmp.targets.withType(KotlinJvmTarget::class.java) { target ->
                    target.compilerOptions.jvmTarget.set(JvmTarget.fromTarget(jvmVersion))
                }
                project.tasks.withType(Test::class.java).configureEach { task ->
                    // 测试的默认账户和数据库不得落到真实用户目录。
                    val home = project.layout.buildDirectory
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
                project.plugins.withId("com.android.kotlin.multiplatform.library") {
                    kmp.targets.withType(KotlinMultiplatformAndroidLibraryTarget::class.java).configureEach { target ->
                        target.compileSdk {
                            version = release(compileSdk) { minorApiLevel = compileSdkMinor }
                        }
                        target.minSdk = 27
                        target.compilerOptions.jvmTarget.set(JvmTarget.fromTarget(jvmVersion))
                        target.withHostTest {}
                    }
                }
            }
        }
    }
}
