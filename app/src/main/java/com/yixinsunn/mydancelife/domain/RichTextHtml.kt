package com.yixinsunn.mydancelife.domain

enum class RichTextSize(val htmlValue: String) {
    SMALL("small"),
    STANDARD("standard"),
    LARGE("large")
}

data class RichTextSpan(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val size: RichTextSize? = null,
    val color: String? = null
)

data class RichTextModel(
    val text: String,
    val spans: List<RichTextSpan>
)

object RichTextHtml {

    private data class StyleKey(
        val bold: Boolean,
        val size: RichTextSize?,
        val color: String?
    )

    private data class OpenTag(
        val bold: Boolean,
        val size: RichTextSize?,
        val color: String?,
        val start: Int
    )

    private val tagRegex = Regex("<[^>]*>")
    private val sizeAttribute = Regex("data-size=\"([^\"]*)\"")
    private val colorAttribute = Regex("data-color=\"(#[0-9A-Fa-f]{6})\"")

    fun toHtml(model: RichTextModel): String {
        if (model.text.isEmpty()) return ""
        val textLength = model.text.length
        val styles = Array(textLength) { linkedSetOf<StyleKey>() }
        model.spans.forEach { span ->
            val start = span.start.coerceIn(0, textLength)
            val end = span.end.coerceIn(0, textLength)
            if (start < end) {
                val key = StyleKey(span.bold, span.size, span.color)
                for (index in start until end) styles[index].add(key)
            }
        }

        val html = StringBuilder()
        var index = 0
        while (index < textLength) {
            var end = index + 1
            while (end < textLength && styles[end] == styles[index]) end++
            html.append(renderRun(model.text.substring(index, end), styles[index]))
            index = end
        }
        return html.toString()
    }

    fun fromHtml(html: String): RichTextModel {
        val text = StringBuilder()
        val spans = mutableListOf<RichTextSpan>()
        val stack = ArrayDeque<OpenTag>()
        var lastIndex = 0

        tagRegex.findAll(html).forEach { match ->
            text.append(unescape(html.substring(lastIndex, match.range.first)))
            lastIndex = match.range.last + 1
            val tag = match.value
            when {
                tag.equals("<b>", ignoreCase = true) ->
                    stack.addLast(OpenTag(true, null, null, text.length))

                tag.startsWith("<span", ignoreCase = true) ->
                    stack.addLast(
                        OpenTag(
                            bold = false,
                            size = parseSize(tag),
                            color = colorAttribute.find(tag)?.groupValues?.get(1),
                            start = text.length
                        )
                    )

                tag.startsWith("</") -> {
                    val open = stack.removeLastOrNull() ?: return@forEach
                    if (open.bold || open.size != null || open.color != null) {
                        spans += RichTextSpan(
                            start = open.start,
                            end = text.length,
                            bold = open.bold,
                            size = open.size,
                            color = open.color
                        )
                    }
                }
            }
        }
        text.append(unescape(html.substring(lastIndex)))
        val mergedSpans = spans
            .groupBy { it.start to it.end }
            .map { (range, group) ->
                RichTextSpan(
                    start = range.first,
                    end = range.second,
                    bold = group.any { it.bold },
                    size = group.firstNotNullOfOrNull { it.size },
                    color = group.firstNotNullOfOrNull { it.color }
                )
            }
        return RichTextModel(
            text = text.toString(),
            spans = mergedSpans.sortedBy { it.start }
        )
    }

    fun toPlainText(html: String): String = fromHtml(html).text

    private fun renderRun(text: String, activeStyles: Set<StyleKey>): String {
        if (activeStyles.isEmpty()) return escape(text)
        val bold = activeStyles.any { it.bold }
        val orderedStyles = activeStyles.toList()
        val size = orderedStyles.lastOrNull { it.size != null }?.size
        val color = orderedStyles.lastOrNull { it.color != null }?.color

        var rendered = escape(text)
        if (bold) rendered = "<b>$rendered</b>"
        if (size != null || color != null) {
            val attributes = buildList {
                size?.let { add("data-size=\"${it.htmlValue}\"") }
                color?.let { add("data-color=\"$it\"") }
            }.joinToString(" ")
            rendered = "<span $attributes>$rendered</span>"
        }
        return rendered
    }

    private fun parseSize(tag: String): RichTextSize? {
        val value = sizeAttribute.find(tag)?.groupValues?.get(1) ?: return null
        return RichTextSize.entries.firstOrNull { it.htmlValue == value }
    }

    private fun escape(text: String): String =
        text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")

    private fun unescape(text: String): String =
        text.replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&amp;", "&")
}
