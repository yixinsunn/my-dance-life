package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RichTextStylerTest {

    private val base = RichTextModel(text = "这里音乐性炸", spans = emptyList())

    @Test
    fun appliesBoldSpan() {
        val updated = RichTextStyler.applyBold(base, 2, 6)

        assertTrue(updated.spans.any { it.bold && it.start == 2 && it.end == 6 })
    }

    @Test
    fun appliesSizeSpan() {
        val updated = RichTextStyler.applySize(base, 0, 2, RichTextSize.LARGE)

        assertTrue(updated.spans.any { it.size == RichTextSize.LARGE && it.start == 0 && it.end == 2 })
    }

    @Test
    fun appliesColorSpan() {
        val updated = RichTextStyler.applyColor(base, 2, 6, "#FF0000")

        assertTrue(updated.spans.any { it.color == "#FF0000" })
    }

    @Test
    fun combinesIndependentStylesWhenSerialized() {
        val styled = RichTextStyler.applyColor(
            RichTextStyler.applyBold(base, 2, 6),
            2,
            6,
            "#FF0000"
        )

        val html = RichTextHtml.toHtml(styled)

        assertTrue(html.contains("<b>"))
        assertTrue(html.contains("data-color=\"#FF0000\""))
        assertEquals("这里音乐性炸", RichTextHtml.fromHtml(html).text)
    }

    @Test
    fun laterColorOverridesEarlierColorOnSameRange() {
        val styled = RichTextStyler.applyColor(
            RichTextStyler.applyColor(base, 2, 6, "#FF0000"),
            2,
            6,
            "#0066FF"
        )

        val html = RichTextHtml.toHtml(styled)

        assertTrue(html.contains("data-color=\"#0066FF\""))
        assertTrue(!html.contains("data-color=\"#FF0000\""))
    }
}
