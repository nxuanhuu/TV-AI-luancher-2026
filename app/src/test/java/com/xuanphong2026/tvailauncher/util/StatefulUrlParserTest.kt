package com.xuanphong2026.tvailauncher.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatefulUrlParserTest {

    private fun urls(s: String) = StatefulUrlParser.parse(s).spans.map { it.url }
    private fun one(input: String, expected: String) = assertEquals(listOf(expected), urls(input))

    @Test fun https() = one("Xem https://google.com.", "https://google.com")
    @Test fun www() = one("(xem www.google.com).", "www.google.com")
    @Test fun domains() = assertEquals(
        listOf("google.com.vn", "vnexpress.net/tin?a=1#b"),
        urls("Vào google.com.vn, vnexpress.net/tin?a=1#b!"))
    @Test fun noFalsePositive() =
        assertTrue(urls("a@gmail.com, v3.7, TP.HCM, https://").isEmpty())
    @Test fun nested() = one(
        "(https://a.org/A_(b_(c_(d)))).", "https://a.org/A_(b_(c_(d)))")
    @Test fun markdown() = one(
        "[Link](https://a.com/x%20%28y%29)!", "https://a.com/x%20%28y%29")
    @Test fun unicode() = one(
        "Xem https://vi.wikipedia.org/wiki/Hà_Nội?", "https://vi.wikipedia.org/wiki/Hà_Nội")
    @Test fun domainBeforeParenthesis() = one("google.com(trang chủ)", "google.com")

    @Test fun incompleteIsHeld() {
        val r = StatefulUrlParser.parse("Xem https://goog", isFinal = false)
        assertTrue(r.spans.isEmpty())
        assertEquals(4, r.safeLength)
    }

    @Test fun everyPrefixAgreesWithFinal() {
        val text = "A https://a.com/(x). B www.b.vn, c.io/p?q=1 xong"
        val full = StatefulUrlParser.parse(text).spans
        for (i in 0..text.length) {
            val r = StatefulUrlParser.parse(text.take(i), isFinal = false)
            assertEquals(full.filter { it.end <= r.safeLength }, r.spans)
        }
    }

    @Test fun spansMatchText() {
        val text = "((www.a.com)) [b.net] http://[ www. ...com ))(( 😀.vn/😀"
        for (i in 0..text.length) {
            val s = text.take(i)
            StatefulUrlParser.parse(s).spans.forEach {
                assertEquals(it.url, s.substring(it.start, it.end))
            }
        }
    }
}
