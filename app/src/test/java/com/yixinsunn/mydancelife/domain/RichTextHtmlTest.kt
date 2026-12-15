package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RichTextHtmlTest {

    private val model = RichTextModel(
        text = "这里音乐性炸",
        spans = listOf(
            RichTextSpan(start = 0, end = 2, bold = true),
            RichTextSpan(start = 2, end = 6, size = RichTextSize.LARGE, color = "#FF0000")
        )
    )

    @Test
    fun serializesSupportedStylesToHtml() {
        val html = RichTextHtml.toHtml(model)

        assertTrue(html.contains("<b>这里</b>"))
        assertTrue(html.contains("data-size=\"large\""))
        assertTrue(html.contains("data-color=\"#FF0000\""))
    }

    @Test
    fun parsesHtmlBackToModel() {
        val parsed = RichTextHtml.fromHtml(RichTextHtml.toHtml(model))

        assertEquals("这里音乐性炸", parsed.text)
        assertEquals(2, parsed.spans.size)
        assertTrue(parsed.spans.any { it.bold })
        assertTrue(parsed.spans.any { it.size == RichTextSize.LARGE && it.color == "#FF0000" })
    }

    @Test
    fun stripsUnknownTagsAndAttributes() {
        val parsed = RichTextHtml.fromHtml(
            "<img src=x onerror=alert(1)><b>重点</b><unknown>尾巴</unknown>"
        )

        assertEquals("重点尾巴", parsed.text)
        assertEquals(1, parsed.spans.size)
    }

    @Test
    fun producesPlainTextShadow() {
        val plain = RichTextHtml.toPlainText(
            "<b>重点</b>&amp;<span data-size=\"large\">音乐性</span>"
        )

        assertEquals("重点&音乐性", plain)
    }

    @Test
    fun escapesUserText() {
        val html = RichTextHtml.toHtml(RichTextModel(text = "<script>", spans = emptyList()))

        assertTrue(html.contains("&lt;script&gt;"))
    }
}
