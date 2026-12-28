package com.xuanphong2026.tvailauncher.ai

import com.xuanphong2026.tvailauncher.model.*
import org.junit.Assert.assertEquals
import org.junit.Test

class LocalCommandsTest {
    private val apps = listOf(TvAppItem("YouTube Morphe", "morphe"), TvAppItem("YouTube", "yt"))

    @Test fun opensExactApp() {
        assertEquals("yt", LocalCommands.parse("Mở YouTube.", apps).target)
        assertEquals("morphe", LocalCommands.parse("mở youtube morphe", apps).target)
    }

    @Test fun ram() = assertEquals(AiAction.KILL_BACKGROUND, LocalCommands.parse("Tối ưu RAM", apps).action)

    @Test fun unknown() = assertEquals(AiAction.UNKNOWN, LocalCommands.parse("kể chuyện", apps).action)
}
