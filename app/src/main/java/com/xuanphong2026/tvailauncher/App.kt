package com.xuanphong2026.tvailauncher

import android.app.Application
import com.xuanphong2026.tvailauncher.system.DeviceInfo
import com.xuanphong2026.tvailauncher.util.AppLog

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppLog.init(this)
        AppLog.i("App", "Khởi động ${BuildConfig.VERSION_NAME} · ${DeviceInfo.summary(false)}")
    }
}
