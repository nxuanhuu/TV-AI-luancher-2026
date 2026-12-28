package com.xuanphong2026.tvailauncher.system

import com.xuanphong2026.tvailauncher.util.AppLog
import android.accessibilityservice.AccessibilityService
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import android.view.KeyEvent
import com.xuanphong2026.tvailauncher.model.RamOptimizationReport
import com.xuanphong2026.tvailauncher.service.TvAccessibilityService

class SystemActionExecutor(private val context: Context, val shell: ShizukuShellBridge) {
    private val audio = context.getSystemService(AudioManager::class.java)

    private fun start(i: Intent?) = i != null && runCatching {
        context.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure { AppLog.e("Intent", i.toString(), it) }.isSuccess

    fun openApp(pkg: String) = start(context.packageManager.getLeanbackLaunchIntentForPackage(pkg)
        ?: context.packageManager.getLaunchIntentForPackage(pkg))

    private val linkPrefixes = listOf("https://www.youtube.com/", "https://youtu.be/", "vnd.youtube:", "netflix://title/")

    /** Chỉ mở link thuộc danh sách cho phép. */
    fun openLink(link: String) = linkPrefixes.any { link.startsWith(it) } &&
        start(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(link)))

    fun openStockLauncher(pkg: String) =
        start(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(pkg))

    fun playPause() {
        listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP).forEach {
            audio.dispatchMediaKeyEvent(KeyEvent(it, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
        }
    }

    private fun volume(dir: Int): Boolean {
        audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, AudioManager.FLAG_SHOW_UI)
        return true
    }

    private fun global(action: Int) = TvAccessibilityService.instance?.performGlobalAction(action) ?: false

    fun control(target: String): Boolean = when (target) {
        "VOLUME_UP" -> volume(AudioManager.ADJUST_RAISE)
        "VOLUME_DOWN" -> volume(AudioManager.ADJUST_LOWER)
        "MUTE" -> volume(AudioManager.ADJUST_MUTE)
        "UNMUTE" -> volume(AudioManager.ADJUST_UNMUTE)
        "OPEN_SETTINGS" -> start(Intent(Settings.ACTION_SETTINGS))
        "OPEN_WIFI" -> start(Intent(Settings.ACTION_WIFI_SETTINGS))
        "OPEN_BLUETOOTH" -> start(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        "HOME" -> global(AccessibilityService.GLOBAL_ACTION_HOME)
        "BACK" -> global(AccessibilityService.GLOBAL_ACTION_BACK)
        "SLEEP" -> Build.VERSION.SDK_INT >= 28 && global(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN)
        else -> false
    }

    private fun freeMb() = ActivityManager.MemoryInfo().also {
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(it)
    }.availMem / 1_048_576

    /** Gọi trên luồng nền. */
    fun clearRam(packages: List<String>): RamOptimizationReport {
        val before = freeMb()
        val am = context.getSystemService(ActivityManager::class.java)
        val others = packages.filter { it != context.packageName }
        // Từ Android 14, app thường không dọn được tiến trình của app khác
        val canKill = Build.VERSION.SDK_INT < 34
        if (canKill) others.forEach { am.killBackgroundProcesses(it) }
        val viaShizuku = shell.hasPermission() && shell.executeWhitelisted("am kill-all").isSuccess
        return RamOptimizationReport(if (canKill) others.size else 0, before, freeMb(), if (viaShizuku) "Shizuku" else "Android API")
    }
}
