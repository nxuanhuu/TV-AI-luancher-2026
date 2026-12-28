package com.xuanphong2026.tvailauncher.util

import org.junit.Assert.assertEquals
import org.junit.Test

class LunarCalendarTest {
    @Test fun knownDates() {
        assertEquals(LunarDate(1, 1, 2024, false), LunarCalendar.fromSolar(10, 2, 2024))
        assertEquals(LunarDate(1, 1, 2025, false), LunarCalendar.fromSolar(29, 1, 2025))
        assertEquals(LunarDate(1, 6, 2025, true), LunarCalendar.fromSolar(25, 7, 2025))
        assertEquals(LunarDate(1, 1, 2026, false), LunarCalendar.fromSolar(17, 2, 2026))
        assertEquals(LunarDate(1, 1, 2027, false), LunarCalendar.fromSolar(6, 2, 2027))
        assertEquals(LunarDate(1, 1, 2007, false), LunarCalendar.fromSolar(17, 2, 2007))
        assertEquals(LunarDate(1, 1, 2030, false), LunarCalendar.fromSolar(2, 2, 2030))
    }
}
