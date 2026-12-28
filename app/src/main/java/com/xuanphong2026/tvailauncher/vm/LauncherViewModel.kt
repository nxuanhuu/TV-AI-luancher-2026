package com.xuanphong2026.tvailauncher.vm

import com.xuanphong2026.tvailauncher.util.AppLog
import android.app.Application
import android.content.Intent
import androidx.compose.runtime.*
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xuanphong2026.tvailauncher.ai.GeminiClient
import com.xuanphong2026.tvailauncher.ai.LocalCommands
import com.xuanphong2026.tvailauncher.ai.DEFAULT_MODEL
import com.xuanphong2026.tvailauncher.data.PrefsManager
import com.xuanphong2026.tvailauncher.model.*
import com.xuanphong2026.tvailauncher.system.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class LauncherViewModel(app: Application) : AndroidViewModel(app) {
    val prefs = PrefsManager(app)
    val system = SystemActionExecutor(app, ShizukuShellBridge())
    private val gemini = GeminiClient()

    var apps by mutableStateOf(listOf<TvAppItem>()); private set
    var reply by mutableStateOf("Xin chào! Bạn cần gì?"); private set
    var busy by mutableStateOf(false); private set
    var pendingCommand by mutableStateOf<String?>(null); private set
    var speak: (String) -> Unit = {}

    init { loadApps() }

    fun loadApps() = viewModelScope.launch {
        apps = withContext(Dispatchers.IO) {
            val pm = getApplication<Application>().packageManager
            listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
                .flatMap { pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(it), 0) }
                .distinctBy { it.activityInfo.packageName }
                .map { TvAppItem(it.loadLabel(pm).toString(), it.activityInfo.packageName,
                    android.graphics.drawable.BitmapDrawable(null, it.loadIcon(pm).toBitmap(96, 96))) }
                .sortedBy { it.label.lowercase() }
        }
    }

    private fun say(text: String) { reply = text; speak(text) }

    fun ask(prompt: String) {
        if (prompt.isBlank() || busy) return
        busy = true
        pendingCommand = null
        reply = "Đang xử lý..."
        viewModelScope.launch {
            val key = prefs.apiKeyFlow.first()
            val model = prefs.modelFlow.first().ifBlank { gemini.findModel(key).getOrNull() ?: DEFAULT_MODEL }
            val ai = gemini.ask(model, key, prompt, apps)
            val offline = ai.action == AiAction.UNKNOWN &&
                (ai.reply.startsWith("Lỗi AI") || ai.reply.startsWith("Chưa cấu hình"))
            val r = if (offline) LocalCommands.parse(prompt, apps) else ai
            if ("HTTP 404" in ai.reply) prefs.saveModel("")
            if (offline) AppLog.e("AI", "Dùng chế độ cục bộ: ${ai.reply}")
            AppLog.i("Lệnh", "action=${r.action} model=$model")
            say(r.reply)
            val ok = when (r.action) {
                AiAction.OPEN_APP -> system.openApp(r.target)
                AiAction.OPEN_LINK -> system.openLink(r.target)
                AiAction.MEDIA_PLAY -> { system.playPause(); true }
                AiAction.SYSTEM_CONTROL -> if (r.target == "CLEAR_RAM") { clearRam(); true } else system.control(r.target)
                AiAction.KILL_BACKGROUND -> { clearRam(); true }
                AiAction.SWITCH_TO_STOCK_LAUNCHER -> system.openStockLauncher(prefs.stockLauncherFlow.first())
                AiAction.SHELL_CMD -> { pendingCommand = r.target.takeIf(system.shell::isCommandWhitelisted); pendingCommand != null }
                else -> true
            }
            if (!ok) AppLog.e("Lệnh", "Thất bại: ${r.action}")
            if (!ok) say("Không thực hiện được lệnh này")
            busy = false
        }
    }

    fun confirmCommand() {
        val command = pendingCommand ?: return
        pendingCommand = null
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { system.shell.executeWhitelisted(command) }
            result.exceptionOrNull()?.let { AppLog.e("Shizuku", "Lệnh lỗi", it) }
            say(result.fold({ "Đã chạy lệnh" }, { it.message ?: "Lỗi" }))
        }
    }

    fun clearRam() = viewModelScope.launch {
        val r = withContext(Dispatchers.IO) { system.clearRam(apps.map { it.packageName }) }
        val limit = if (r.killedCount == 0 && r.methodUsed != "Shizuku")
            ". Android 14 trở lên cần Shizuku mới dọn được app khác" else ""
        AppLog.i("RAM", r.toString())
        say("RAM trống: ${r.beforeFreeMb} → ${r.afterFreeMb} MB (${r.methodUsed})$limit")
    }

    fun saveKey(key: String) = viewModelScope.launch {
        reply = "Đang kiểm tra API Key..."
        gemini.findModel(key.trim()).fold(
            { AppLog.i("Key", "Hợp lệ, model=$it"); prefs.saveApiKey(key); prefs.saveModel(it); say("API Key hợp lệ, đang dùng $it") },
            { AppLog.e("Key", "Kiểm tra lỗi", it); say(it.message ?: "Không kiểm tra được API Key") })
    }
}
