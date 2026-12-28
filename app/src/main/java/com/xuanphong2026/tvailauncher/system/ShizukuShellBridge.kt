package com.xuanphong2026.tvailauncher.system

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

class ShizukuShellBridge {
    private val allowed = listOf("pm list packages -3", "am force-stop ", "am kill-all", "cmd role ",
        "settings put ", "settings get ", "wm density ")

    fun hasPermission() = runCatching {
        Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun requestPermission() = runCatching { if (Shizuku.pingBinder()) Shizuku.requestPermission(1) }

    fun isCommandWhitelisted(c: String) = c.none { it in ";&|`$<>\n" } && allowed.any { c.startsWith(it) }

    /** Gọi trên luồng nền. */
    fun executeWhitelisted(command: String): Result<String> = runCatching {
        require(isCommandWhitelisted(command)) { "Lệnh không nằm trong danh sách trắng" }
        check(hasPermission()) { "Chưa cấp quyền Shizuku" }
        val method = Shizuku::class.java.getDeclaredMethod("newProcess",
            Array<String>::class.java, Array<String>::class.java, String::class.java)
        method.isAccessible = true
        val p = method.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
        val out = p.inputStream.bufferedReader().readText()
        check(p.waitFor() == 0) { "Lệnh thất bại" }
        out
    }
}
