package com.yixinsunn.mydancelife.domain

object RichTextStyler {

    fun applyBold(model: RichTextModel, start: Int, end: Int): RichTextModel =
        addSpan(model, RichTextSpan(start = start, end = end, bold = true))

    fun applySize(
        model: RichTextModel,
        start: Int,
        end: Int,
        size: RichTextSize
    ): RichTextModel =
        addSpan(model, RichTextSpan(start = start, end = end, size = size))

    fun applyColor(
        model: RichTextModel,
        start: Int,
        end: Int,
        color: String
    ): RichTextModel =
        addSpan(model, RichTextSpan(start = start, end = end, color = color))

    private fun addSpan(model: RichTextModel, span: RichTextSpan): RichTextModel {
        if (span.start >= span.end) return model
        return model.copy(spans = model.spans + span)
    }
}
