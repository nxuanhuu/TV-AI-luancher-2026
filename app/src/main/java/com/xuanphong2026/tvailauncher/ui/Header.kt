package com.xuanphong2026.tvailauncher.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.xuanphong2026.tvailauncher.util.LunarCalendar
import java.util.Calendar
import java.util.TimeZone
import kotlinx.coroutines.delay

/** Chữ nổi khối: các lớp tối xếp lệch phía sau, lớp sáng ở trên. */
@Composable
fun Text3D(text: String, size: TextUnit, color: Color = Color.White) = Box {
    val style = TextStyle(fontSize = size, fontWeight = FontWeight.ExtraBold)
    for (i in 4 downTo 1) {
        Text(text, Modifier.offset(i.dp, i.dp), color = Color(0xFF3A2400), style = style)
    }
    Text(text, color = color, style = style.copy(shadow = Shadow(Color.Black, Offset(0f, 2f), 6f)))
}

private fun vietnamNow() = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))

@Composable
fun Header() {
    val now by produceState(initialValue = vietnamNow()) {
        while (true) {
            value = vietnamNow()
            delay(5_000)
        }
    }
    val d = now.get(Calendar.DAY_OF_MONTH)
    val m = now.get(Calendar.MONTH) + 1
    val y = now.get(Calendar.YEAR)
    val lunar = remember(d, m, y) { LunarCalendar.fromSolar(d, m, y) }
    val weekday = listOf("Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy")[
        now.get(Calendar.DAY_OF_WEEK) - 1]
    val leap = if (lunar.leap) " nhuận" else ""

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text3D("TV-AI-Luancher", 30.sp, Color(0xFFFFC857))
        Column(horizontalAlignment = Alignment.End) {
            Text3D("%02d:%02d".format(now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE)), 46.sp)
            Text3D("$weekday, $d/$m/$y", 20.sp)
            Text3D("Âm lịch ${lunar.day}/${lunar.month}$leap · năm ${LunarCalendar.yearName(lunar.year)}",
                18.sp, Color(0xFFFFC857))
            Text3D("Ngày ${LunarCalendar.dayName(d, m, y)}", 16.sp)
        }
    }
}
