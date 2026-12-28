package com.xuanphong2026.tvailauncher.util

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Log ra file. Không ghi API Key hay nội dung câu hỏi. */
object AppLog {
    private const val MAX_BYTES = 256 * 1024L
    private var file: File? = null
    private val secret = Regex("(AIza|AQ\\.)[A-Za-z0-9_.\\-]{10,}")

    fun init(context: Context) {
        file = File(context.getExternalFilesDir(null) ?: context.filesDir, "app.log")
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            e("CRASH", "Luồng ${thread.name}", error)
            previous?.uncaughtException(thread, error)
        }
    }

    fun i(tag: String, message: String) = write("I", tag, message)

    fun e(tag: String, message: String, error: Throwable? = null) =
        write("E", tag, if (error == null) message else message + "\n" + Log.getStackTraceString(error))

    @Synchronized
    private fun write(level: String, tag: String, message: String) {
        val clean = secret.replace(message, "[ĐÃ ẨN]")
        Log.println(if (level == "E") Log.ERROR else Log.INFO, "TVAI/$tag", clean)
        runCatching {
            val f = file ?: return
            if (f.length() > MAX_BYTES) {
                val old = File(f.path + ".1")
                old.delete()
                f.renameTo(old)
            }
            val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            f.appendText("$time $level/$tag: $clean\n")
        }
    }

    @Synchronized
    fun tail(lines: Int = 10): String =
        runCatching { file!!.readLines().takeLast(lines).joinToString("\n") }.getOrDefault("Chưa có log")
}
