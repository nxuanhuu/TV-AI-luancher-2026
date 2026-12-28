package com.xuanphong2026.tvailauncher.service

import com.xuanphong2026.tvailauncher.util.AppLog
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class TvAccessibilityService : AccessibilityService() {
    companion object { var instance: TvAccessibilityService? = null }
    override fun onServiceConnected() { instance = this; AppLog.i("TroNang", "Đã kết nối") }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { instance = null; super.onDestroy() }
}
