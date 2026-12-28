package com.xuanphong2026.tvailauncher.ai

import com.xuanphong2026.tvailauncher.model.*

/** Lệnh cơ bản chạy không cần AI. */
object LocalCommands {
    const val NOTICE = "⚠️ Hiện tại không thể kết nối AI, đang dùng chế độ điều khiển cục bộ!"

    fun parse(input: String, apps: List<TvAppItem>): AiCommandResult {
        val text = java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFC)
            .lowercase().trim().trimEnd('.', '!', '?')
        fun result(action: AiAction, target: String = "") = AiCommandResult(NOTICE, action, target)
        fun control(target: String) = result(AiAction.SYSTEM_CONTROL, target)
        Regex("tìm (.+) trên youtube").matchEntire(text)?.let {
            val query = java.net.URLEncoder.encode(it.groupValues[1], "UTF-8")
            return result(AiAction.OPEN_LINK, "https://www.youtube.com/results?search_query=$query")
        }
        return when (text) {
            "dọn ram", "tối ưu ram" -> result(AiAction.KILL_BACKGROUND)
            "tăng âm lượng" -> control("VOLUME_UP")
            "giảm âm lượng" -> control("VOLUME_DOWN")
            "về màn hình chính" -> control("HOME")
            "quay lại" -> control("BACK")
            "mở cài đặt" -> control("OPEN_SETTINGS")
            else -> apps.firstOrNull { text == "mở " + it.label.lowercase() }
                ?.let { result(AiAction.OPEN_APP, it.packageName) }
                ?: result(AiAction.UNKNOWN)
        }
    }
}
