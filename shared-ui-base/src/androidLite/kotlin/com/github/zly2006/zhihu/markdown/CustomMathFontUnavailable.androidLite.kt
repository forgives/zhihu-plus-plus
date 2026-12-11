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

package com.github.zly2006.zhihu.markdown

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import com.github.zly2006.zhihu.platform.SettingsStore
import com.hrm.markdown.renderer.MarkdownMathRenderer

/** Fork：Lite 包不含提椠引擎；公式走 HRM 默认渲染，不提供自定义数学字体入口。 */
actual val isCustomMathFontSupported: Boolean = false

@Composable
actual fun rememberCustomMarkdownMathRenderer(fontBytes: ByteArray?, hostTextStyle: TextStyle): MarkdownMathRenderer? = null

internal actual fun validateDisplayFont(bytes: ByteArray): Unit =
    error("Custom math fonts are unavailable in the Lite build")

internal actual suspend fun loadCustomMathFont(font: ImportedMathFont): ByteArray =
    error("Custom math fonts are unavailable in the Lite build")

actual suspend fun importMathFont(settings: SettingsStore, name: String, bytes: ByteArray): Unit =
    error("Custom math fonts are unavailable in the Lite build")

actual suspend fun selectMathFont(settings: SettingsStore, font: ImportedMathFont?): Unit =
    error("Custom math fonts are unavailable in the Lite build")

actual suspend fun deleteMathFont(settings: SettingsStore, font: ImportedMathFont): Unit =
    error("Custom math fonts are unavailable in the Lite build")
