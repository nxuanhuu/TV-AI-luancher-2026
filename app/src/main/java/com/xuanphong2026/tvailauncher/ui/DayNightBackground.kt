package com.xuanphong2026.tvailauncher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.xuanphong2026.tvailauncher.R
import java.util.Calendar
import kotlinx.coroutines.delay

// Ban ngày từ 06:00 đến trước 18:00
private fun isDayNow() = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) in 6..17

@Composable
fun DayNightBackground(content: @Composable BoxScope.() -> Unit) {
    val isDay by produceState(initialValue = isDayNow()) {
        while (true) {
            value = isDayNow()
            delay(60_000)
        }
    }
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(if (isDay) R.drawable.bg_day else R.drawable.bg_night),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Lớp tối để chữ dễ đọc, ban ngày cần đậm hơn
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (isDay) 0.45f else 0.25f)))
        content()
    }
}
