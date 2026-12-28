package com.xuanphong2026.tvailauncher.util

/** end là chỉ số loại trừ: text.substring(start, end) == url */
data class UrlSpan(val start: Int, val end: Int, val url: String)

/** safeLength: phần đầu văn bản đã ổn định, được phép chuyển sang bước tách câu. */
data class ParseResult(val spans: List<UrlSpan>, val safeLength: Int)

object StatefulUrlParser {

    private val START = Regex(
        """(?<![\p{L}\p{M}\p{N}@._/-])(?:https?://|www\.|""" +
        """(?:[\p{L}\p{M}\p{N}-]+\.)+(?:com|net|org|vn|io|dev|ai|edu|gov|info)""" +
        """(?![\p{L}\p{M}\p{N}_-]|\.[\p{L}\p{N}]))""",
        RegexOption.IGNORE_CASE
    )
    private const val STOP = "<>\"“”«»`{}|。，！？"
    private const val TRAILING = ".,;:!?'’…*"

    /**
     * text là toàn bộ nội dung đã nhận (cộng dồn các chunk).
     * isFinal = false: giữ lại từ cuối cùng vì nó có thể còn dài thêm.
     */
    fun parse(text: String, isFinal: Boolean = true): ParseResult {
        val safe = if (isFinal) text.length
                   else text.indexOfLast { it.isWhitespace() } + 1
        val spans = mutableListOf<UrlSpan>()
        var from = 0
        while (from < safe) {
            val match = START.find(text, from) ?: break
            val start = match.range.first
            val head = match.range.last + 1
            val isPrefix = match.value.endsWith("/") || match.value.equals("www.", true)
            from = head
            if (isPrefix && text.getOrNull(head)?.isLetterOrDigit() != true) continue
            // Tên miền trần chỉ kéo dài khi theo sau là path, query, fragment, port
            val extend = isPrefix || text.getOrNull(head)?.let { it in "/?#:" } == true
            var end = if (extend) scanEnd(text, head) else head
            while (end > head && text[end - 1] in TRAILING) end--
            from = end
            if (end <= safe) spans += UrlSpan(start, end, text.substring(start, end))
        }
        return ParseResult(spans, safe)
    }

    private fun scanEnd(text: String, head: Int): Int {
        val closers = ArrayDeque<Char>()
        var hasPath = false
        var i = head
        while (i < text.length) {
            val c = text[i]
            if (c.isWhitespace() || c in STOP) break
            when (c) {
                '/', '?', '#' -> hasPath = true
                '(', '[' -> {
                    if (!hasPath) return i
                    closers.addLast(if (c == '(') ')' else ']')
                }
                ')', ']' -> {
                    if (closers.lastOrNull() != c) return i
                    closers.removeLast()
                }
            }
            i++
        }
        return i
    }
}
