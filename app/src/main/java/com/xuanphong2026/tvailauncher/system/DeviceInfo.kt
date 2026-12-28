package com.xuanphong2026.tvailauncher.system

import android.os.Build

object DeviceInfo {
    fun summary(shizuku: Boolean) = "${Build.BRAND} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} " +
        "(API ${Build.VERSION.SDK_INT}) · Shizuku: ${if (shizuku) "đã cấp quyền" else "chưa"}"
}
