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

package com.github.zly2006.zhihu.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import com.github.zly2006.zhihu.navigation.NavDestination
import com.github.zly2006.zhihu.navigation.withReadingQueueSource
import com.github.zly2006.zhihu.util.Log
import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.Executors

/**
 * 导航历史存储。进程内单例（[get]），内存数据只在主线程读写；
 * 序列化与写盘在后台线程执行，add 触发的保存做防抖合并，
 * 避免每次导航都在主线程全量序列化并重写整个历史文件。
 */
class HistoryStorage private constructor(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val _history = linkedMapOf<NavDestination, NavDestination>()
    val history: List<NavDestination> get() = _history.values.reversed()

    private val diskExecutor = Executors.newSingleThreadExecutor { runnable -> Thread(runnable, "history-disk") }
    private val mainHandler = Handler(Looper.getMainLooper())
    private var saveScheduled = false

    init {
        load()
    }

    fun add(data: NavDestination) {
        val historyDestination = data.withReadingQueueSource(null)
        ContextCompat.getMainExecutor(appContext).execute {
            this._history.remove(historyDestination)
            this._history[historyDestination] = historyDestination
            while (this._history.size > 1000) {
                this._history.remove(this._history.keys.first())
            }
            scheduleSave()
        }
    }

    fun save() {
        // 主线程上只做引用快照，多态 JSON 序列化与写盘交给后台线程
        val snapshot = ArrayList(_history.values)
        diskExecutor.execute {
            try {
                val json = Json.encodeToString(snapshot)
                File(appContext.filesDir, "history.json").writeText(json)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save history", e)
            }
        }
    }

    fun load() {
        val file = File(appContext.filesDir, "history.json")
        if (file.exists()) {
            runCatching {
                val json = file.readText()
                val data = Json.decodeFromString<List<NavDestination>>(json)
                data
                    .map { it.withReadingQueueSource(null) }
                    .forEach { _history[it] = it }
            }
        }
    }

    fun post(data: NavDestination) {
        val historyDestination = data.withReadingQueueSource(null)
        if (historyDestination in _history) {
            _history[historyDestination] = historyDestination
        }
    }

    fun clearAndSave() {
        ContextCompat.getMainExecutor(appContext).execute {
            _history.clear()
            save()
        }
    }

    /** 500ms 内的多次导航合并为一次落盘；到点后在主线程取快照，再由后台线程写盘。 */
    private fun scheduleSave() {
        if (saveScheduled) return
        saveScheduled = true
        mainHandler.postDelayed({
            saveScheduled = false
            save()
        }, SAVE_DEBOUNCE_MILLIS)
    }

    companion object {
        private const val TAG = "HistoryStorage"
        private const val SAVE_DEBOUNCE_MILLIS = 500L

        @Volatile
        private var instance: HistoryStorage? = null

        fun get(context: Context): HistoryStorage = instance ?: synchronized(this) {
            instance ?: HistoryStorage(context).also { instance = it }
        }
    }
}
