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

package com.github.zly2006.zhihu.toolchain.androidglue.tasks

import org.jetbrains.amper.plugins.ExecutionAvoidance
import org.jetbrains.amper.plugins.Input
import org.jetbrains.amper.plugins.Output
import org.jetbrains.amper.plugins.TaskAction
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

private fun gitHash(projectRoot: String): String {
    System
        .getenv("ZHIHU_GIT_HASH")
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?.let { return it }
    return try {
        val process =
            ProcessBuilder("git", "--no-replace-objects", "rev-parse", "--short=7", "HEAD")
                .directory(File(projectRoot))
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .apply {
                    environment().keys.filter { it.startsWith("GIT_") }.forEach { environment().remove(it) }
                }.start()
        val stdout = process.inputStream
            .bufferedReader()
            .use { it.readText() }
            .trim()
        val exitCode = process.waitFor()
        if (exitCode == 0 && stdout.isNotEmpty()) stdout else "unknown"
    } catch (_: Exception) {
        "unknown"
    }
}

private fun copyExternalResources(source: Path, target: Path) {
    require(Files.isDirectory(source)) { "External resources directory does not exist: $source" }
    Files.walk(source).use { stream ->
        stream.forEach { path ->
            val relative = source.relativize(path)
            if (relative.map { it.toString() }.any { it.startsWith(".") }) return@forEach
            val destination = target.resolve(relative.toString())
            when {
                Files.isDirectory(path) -> {
                    Files.createDirectories(destination)
                }

                Files.isRegularFile(path) -> {
                    Files.createDirectories(destination.parent)
                    Files.copy(path, destination, StandardCopyOption.REPLACE_EXISTING)
                }
            }
        }
    }
}

/** 生成构建元信息与外部共享资源，供 Android APK 的 `assets/` 使用。 */
@OptIn(ExperimentalPathApi::class)
@TaskAction(executionAvoidance = ExecutionAvoidance.Disabled)
fun generateAppResources(
    versionName: String,
    versionCode: Int,
    projectRoot: String,
    @Input externalResourcesDir: Path,
    @Output outputDir: Path,
) {
    val assetsDir = outputDir.resolve("assets")
    if (Files.exists(assetsDir)) assetsDir.deleteRecursively()
    Files.createDirectories(assetsDir)

    val hash = gitHash(projectRoot)
    Files.writeString(
        assetsDir.resolve("zhihu-build-info.properties"),
        "versionName=$versionName\nversionCode=$versionCode\ngitHash=$hash\n",
    )
    copyExternalResources(externalResourcesDir, assetsDir)

    println("Generated app resources in $outputDir: versionName=$versionName versionCode=$versionCode gitHash=$hash")
}
