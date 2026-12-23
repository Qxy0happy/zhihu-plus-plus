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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.github.qxy0happy.zhihuplusnext.toolchain.quality

import org.jetbrains.amper.plugins.Classpath
import org.jetbrains.amper.plugins.Input
import org.jetbrains.amper.plugins.TaskAction
import java.io.File
import java.nio.file.Files
import java.nio.file.Path

private val excludedDirectories =
    setOf(
        ".cache",
        ".git",
        ".idea",
        ".jj",
        ".kotlin",
        ".venv",
        ".worktrees",
        "build",
        "dist",
        "node_modules",
        "out",
        "target",
    )

private fun collectKotlinFiles(root: Path): List<Path> {
    val files = mutableListOf<Path>()

    fun walk(directory: Path) {
        Files.newDirectoryStream(directory).use { entries ->
            for (entry in entries) {
                val name = entry.fileName.toString()
                if (Files.isSymbolicLink(entry)) {
                    continue
                }
                if (Files.isDirectory(entry)) {
                    if (name !in excludedDirectories) {
                        walk(entry)
                    }
                } else if (Files.isRegularFile(entry) && (name.endsWith(".kt") || name.endsWith(".kts"))) {
                    files.add(entry)
                }
            }
        }
    }

    walk(root)
    return files.sortedBy { relativePath(root, it) }
}

/** 用 Toolchain 解析出的 ktlint CLI 检查或格式化仓库内全部手写 Kotlin 文件。 */
@TaskAction
fun ktlintTask(
    @Input classpath: Classpath,
    projectRoot: String,
    format: Boolean = false,
) {
    val root = Path.of(projectRoot).toAbsolutePath().normalize()
    require(Files.isDirectory(root)) { "Project root does not exist: $root" }
    val files = collectKotlinFiles(root)
    if (files.isEmpty()) {
        error("No Kotlin sources found under $root")
    }
    val javaHome = System.getProperty("java.home") ?: error("java.home is not set")
    val javaExecutable =
        Path
            .of(javaHome, "bin", if (System.getProperty("os.name").startsWith("Windows")) "java.exe" else "java")
            .toString()
    val classpathValue = classpath.resolvedFiles.joinToString(File.pathSeparator) { it.toString() }
    val command =
        buildList {
            add(javaExecutable)
            add("--enable-native-access=ALL-UNNAMED")
            add("--sun-misc-unsafe-memory-access=allow")
            add("-cp")
            add(classpathValue)
            add("io.github.ktlint.core.Main")
            if (format) {
                add("--format")
            }
            files.forEach { add(relativePath(root, it)) }
        }
    println("Running ktlint ${if (format) "format" else "check"} on ${files.size} Kotlin files with ${classpath.resolvedFiles.size} classpath entries")
    val process =
        ProcessBuilder(command)
            .directory(root.toFile())
            .redirectErrorStream(true)
            .start()
    val output = process.inputStream.bufferedReader().use { it.readText() }
    if (output.isNotEmpty()) {
        print(output)
    }
    val exitCode = process.waitFor()
    if (exitCode != 0) {
        error("ktlint ${if (format) "format" else "check"} failed with exit code $exitCode")
    }
}

private fun relativePath(root: Path, file: Path): String =
    root.relativize(file).joinToString("/") { it.toString() }
