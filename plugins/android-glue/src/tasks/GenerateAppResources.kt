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

package com.github.qxy0happy.zhihuplusnext.toolchain.androidglue.tasks

import org.jetbrains.amper.plugins.ExecutionAvoidance
import org.jetbrains.amper.plugins.Input
import org.jetbrains.amper.plugins.Output
import org.jetbrains.amper.plugins.TaskAction
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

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

private fun copyIfChanged(source: Path, target: Path) {
    if (Files.isRegularFile(target) &&
        Files.size(source) == Files.size(target) &&
        Files.mismatch(source, target) == -1L
    ) {
        return
    }
    Files.createDirectories(target.parent)
    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING)
}

private fun writeIfChanged(target: Path, content: String) {
    val bytes = content.toByteArray(Charsets.UTF_8)
    if (Files.isRegularFile(target) &&
        Files.size(target) == bytes.size.toLong() &&
        Files.readAllBytes(target).contentEquals(bytes)
    ) {
        return
    }
    Files.write(target, bytes)
}

private fun syncExternalResources(source: Path, target: Path) {
    require(Files.isDirectory(source)) { "External resources directory does not exist: $source" }
    Files.createDirectories(target)
    val expected = mutableSetOf<String>()
    Files.walk(source).use { stream ->
        stream.forEach { path ->
            val relative = source.relativize(path)
            if (relative.nameCount == 0 || relative.any { it.toString().startsWith(".") }) return@forEach
            val destination = target.resolve(relative.toString())
            when {
                Files.isDirectory(path) -> {
                    Files.createDirectories(destination)
                }

                Files.isRegularFile(path) -> {
                    expected.add(relative.joinToString("/") { it.toString() })
                    copyIfChanged(path, destination)
                }
            }
        }
    }
    val stale =
        Files.walk(target).use { stream ->
            stream
                .filter { Files.isRegularFile(it) }
                .map { target.relativize(it).joinToString("/") { part -> part.toString() } }
                .filter { it != "zhihu-build-info.properties" && it !in expected }
                .toList()
        }
    stale.forEach { Files.delete(target.resolve(it)) }
}

/** 生成构建元信息与外部共享资源，供 Android APK 的 `assets/` 使用。 */
@TaskAction(executionAvoidance = ExecutionAvoidance.Disabled)
fun generateAppResources(
    versionName: String,
    versionCode: Int,
    projectRoot: String,
    @Input externalResourcesDir: Path,
    @Output outputDir: Path,
) {
    val assetsDir = outputDir.resolve("assets")
    Files.createDirectories(assetsDir)

    val hash = gitHash(projectRoot)
    writeIfChanged(
        assetsDir.resolve("zhihu-build-info.properties"),
        "versionName=$versionName\nversionCode=$versionCode\ngitHash=$hash\n",
    )
    syncExternalResources(externalResourcesDir, assetsDir)

    println("Generated app resources in $outputDir: versionName=$versionName versionCode=$versionCode gitHash=$hash")
}
