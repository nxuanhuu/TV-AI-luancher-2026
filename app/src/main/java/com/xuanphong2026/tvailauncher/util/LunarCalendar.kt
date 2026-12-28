package com.xuanphong2026.tvailauncher.util

import kotlin.math.floor
import kotlin.math.sin

data class LunarDate(val day: Int, val month: Int, val year: Int, val leap: Boolean)

/** Thuật toán Hồ Ngọc Đức, múi giờ Việt Nam UTC+7. */
object LunarCalendar {
    private const val DR = Math.PI / 180
    private const val SYN = 29.530588853
    private val CAN = "Giáp Ất Bính Đinh Mậu Kỷ Canh Tân Nhâm Quý".split(" ")
    private val CHI = "Tý Sửu Dần Mão Thìn Tỵ Ngọ Mùi Thân Dậu Tuất Hợi".split(" ")

    fun yearName(y: Int) = "${CAN[(y + 6) % 10]} ${CHI[(y + 8) % 12]}"
    fun dayName(d: Int, m: Int, y: Int) = jd(d, m, y).let { "${CAN[(it + 9) % 10]} ${CHI[(it + 1) % 12]}" }

    private fun jd(d: Int, m: Int, y: Int): Int {
        val a = (14 - m) / 12
        val yy = y + 4800 - a
        val mm = m + 12 * a - 3
        return d + (153 * mm + 2) / 5 + 365 * yy + yy / 4 - yy / 100 + yy / 400 - 32045
    }

    private fun newMoon(k: Int): Int {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val base = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3 +
            0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * DR)
        val m = (359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3) * DR
        val p = (306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3) * DR
        val f = (21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3) * DR
        val c = (0.1734 - 0.000393 * t) * sin(m) + 0.0021 * sin(2 * m) - 0.4068 * sin(p) +
            0.0161 * sin(2 * p) - 0.0004 * sin(3 * p) + 0.0104 * sin(2 * f) - 0.0051 * sin(m + p) -
            0.0074 * sin(m - p) + 0.0004 * sin(2 * f + m) - 0.0004 * sin(2 * f - m) -
            0.0006 * sin(2 * f + p) + 0.0010 * sin(2 * f - p) + 0.0005 * sin(2 * p + m)
        val dt = -0.000278 + 0.000265 * t + 0.000262 * t2
        return floor(base + c - dt + 0.5 + 7.0 / 24).toInt()
    }

    private fun sun(day: Int): Int {
        val t = (day - 2451545.5 - 7.0 / 24) / 36525
        val t2 = t * t
        val m = (357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2) * DR
        val l = 280.46645 + 36000.76983 * t + 0.0003032 * t2 +
            (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(m) +
            (0.019993 - 0.000101 * t) * sin(2 * m) + 0.000290 * sin(3 * m)
        return floor(l.mod(360.0) / 30).toInt()
    }

    private fun month11(y: Int): Int {
        val k = floor((jd(31, 12, y) - 2415021) / SYN).toInt()
        val nm = newMoon(k)
        return if (sun(nm) >= 9) newMoon(k - 1) else nm
    }

    private fun leapOffset(a11: Int): Int {
        val k = floor((a11 - 2415021.076998695) / SYN + 0.5).toInt()
        var i = 1
        var arc = sun(newMoon(k + i))
        var last: Int
        do {
            last = arc
            i++
            arc = sun(newMoon(k + i))
        } while (arc != last && i < 14)
        return i - 1
    }

    fun fromSolar(d: Int, m: Int, y: Int): LunarDate {
        val dn = jd(d, m, y)
        val k = floor((dn - 2415021.076998695) / SYN).toInt()
        var start = newMoon(k + 1)
        if (start > dn) start = newMoon(k)
        var a11 = month11(y)
        var b11 = a11
        var year: Int
        if (a11 >= start) {
            year = y
            a11 = month11(y - 1)
        } else {
            year = y + 1
            b11 = month11(y + 1)
        }
        val diff = (start - a11) / 29
        var month = diff + 11
        var leap = false
        if (b11 - a11 > 365) {
            val off = leapOffset(a11)
            if (diff >= off) {
                month = diff + 10
                leap = diff == off
            }
        }
        if (month > 12) month -= 12
        if (month >= 11 && diff < 4) year--
        return LunarDate(dn - start + 1, month, year, leap)
    }
}
