package com.xuanphong2026.tvailauncher.receiver

import android.content.*
import com.xuanphong2026.tvailauncher.MainActivity

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        // Android 10+ có thể chặn; khi đặt làm Home mặc định thì hệ thống tự mở
        runCatching {
            context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
