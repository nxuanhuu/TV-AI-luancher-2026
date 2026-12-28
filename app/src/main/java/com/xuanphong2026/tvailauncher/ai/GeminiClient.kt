package com.xuanphong2026.tvailauncher.ai

import com.xuanphong2026.tvailauncher.model.*
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

const val DEFAULT_MODEL = "gemini-3.8-flash"

class GeminiClient {
    private fun parts(text: String) = JSONArray().put(JSONObject().put("text", text))

    /** Kiểm tra key bằng API và chọn bản Flash ổn định mới nhất mà key dùng được. */
    suspend fun findModel(apiKey: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val c = URL("https://generativelanguage.googleapis.com/v1beta/models?pageSize=1000")
                .openConnection() as HttpURLConnection
            c.connectTimeout = 10_000
            c.readTimeout = 15_000
            c.setRequestProperty("x-goog-api-key", apiKey)
            try {
                if (c.responseCode !in 200..299) error("API Key không dùng được (HTTP ${c.responseCode})")
                val list = JSONObject(c.inputStream.bufferedReader().use { it.readText() }).getJSONArray("models")
                val pattern = Regex("models/(gemini-(\\d+(?:\\.\\d+)?)-flash)")
                (0 until list.length()).map { list.getJSONObject(it) }
                    .filter { "generateContent" in it.optString("supportedGenerationMethods") }
                    .mapNotNull { pattern.matchEntire(it.getString("name")) }
                    .maxByOrNull { it.groupValues[2].toDouble() }?.groupValues?.get(1)
                    ?: error("Không tìm thấy model Flash phù hợp")
            } finally { c.disconnect() }
        }
    }

    suspend fun ask(model: String, apiKey: String, prompt: String, apps: List<TvAppItem>): AiCommandResult = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext AiCommandResult("Chưa cấu hình Gemini API Key.", AiAction.UNKNOWN)
        val system = "Bạn là trợ lý của TV AI Launcher. Chỉ trả về 1 JSON: " +
            """{"reply":"<=25 từ tiếng Việt","action":"${AiAction.entries.joinToString("|")}","target":"..."}. """ +
            "SYSTEM_CONTROL: VOLUME_UP, VOLUME_DOWN, MUTE, UNMUTE, OPEN_SETTINGS, OPEN_WIFI, OPEN_BLUETOOTH, HOME, BACK, SLEEP, CLEAR_RAM. " +
            "OPEN_LINK: target là link https://www.youtube.com/... . OPEN_APP: target là package. Ứng dụng: " + apps.joinToString { "${it.label}:${it.packageName}" }
        val body = JSONObject()
            .put("systemInstruction", JSONObject().put("parts", parts(system)))
            .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", parts(prompt))))
            .put("generationConfig", JSONObject().put("responseMimeType", "application/json"))
        var conn: HttpURLConnection? = null
        try {
            conn = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
                .openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 10_000
            conn.readTimeout = 30_000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("x-goog-api-key", apiKey)
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            val text = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                .getJSONArray("candidates").getJSONObject(0).getJSONObject("content")
                .getJSONArray("parts").getJSONObject(0).getString("text")
            val o = JSONObject(text.substring(text.indexOf('{'), text.lastIndexOf('}') + 1))
            val action = runCatching { AiAction.valueOf(o.optString("action")) }.getOrDefault(AiAction.UNKNOWN)
            AiCommandResult(o.optString("reply", "Đã nhận lệnh."), action, o.optString("target").trim())
        } catch (e: Exception) {
            AiCommandResult("Lỗi AI: ${e.message?.take(60)}", AiAction.UNKNOWN)
        } finally { conn?.disconnect() }
    }
}
