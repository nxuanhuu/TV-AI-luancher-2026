package com.xuanphong2026.tvailauncher.model

import android.graphics.drawable.Drawable

enum class AiAction { OPEN_APP, OPEN_LINK, MEDIA_PLAY, SYSTEM_CONTROL, ASK_INFO, SHELL_CMD, KILL_BACKGROUND, SWITCH_TO_STOCK_LAUNCHER, UNKNOWN }
data class AiCommandResult(val reply: String, val action: AiAction, val target: String = "")
data class TvAppItem(val label: String, val packageName: String, val icon: Drawable? = null)
data class RamOptimizationReport(val killedCount: Int, val beforeFreeMb: Long, val afterFreeMb: Long, val methodUsed: String)
