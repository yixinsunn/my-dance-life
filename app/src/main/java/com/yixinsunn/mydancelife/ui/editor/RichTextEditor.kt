package com.yixinsunn.mydancelife.ui.editor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import com.yixinsunn.mydancelife.domain.InputLimits
import com.yixinsunn.mydancelife.domain.RichTextModel
import com.yixinsunn.mydancelife.domain.RichTextSize
import com.yixinsunn.mydancelife.domain.RichTextStyler

private val palette = listOf(
    "红" to "#FF0000",
    "橙" to "#FF8C00",
    "绿" to "#00AA00",
    "蓝" to "#0066FF",
    "紫" to "#8000FF",
    "黑" to "#000000"
)

@Composable
fun RichTextEditor(
    initialModel: RichTextModel,
    onModelChange: (RichTextModel) -> Unit
) {
    var model by remember { mutableStateOf(initialModel) }
    var value by remember { mutableStateOf(TextFieldValue(initialModel.text)) }

    fun applyStyle(transform: (RichTextModel, Int, Int) -> RichTextModel) {
        val start = value.selection.min
        val end = value.selection.max
        val rangeStart = if (start == end) 0 else start
        val rangeEnd = if (start == end) model.text.length else end
        model = transform(model, rangeStart, rangeEnd)
        onModelChange(model)
    }

    Column {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            TextButton(onClick = { applyStyle(RichTextStyler::applyBold) }) {
                Text("加粗")
            }
            listOf(
                "小" to RichTextSize.SMALL,
                "标准" to RichTextSize.STANDARD,
                "大" to RichTextSize.LARGE
            ).forEach { (label, size) ->
                TextButton(onClick = {
                    applyStyle { current, start, end ->
                        RichTextStyler.applySize(current, start, end, size)
                    }
                }) {
                    Text(label)
                }
            }
            palette.forEach { (label, color) ->
                TextButton(onClick = {
                    applyStyle { current, start, end ->
                        RichTextStyler.applyColor(current, start, end, color)
                    }
                }) {
                    Text(label, color = hexColor(color))
                }
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = { updated ->
                if (updated.text.length <= InputLimits.RICH_NOTE_MAX_LENGTH) {
                    value = updated
                    val text = updated.text
                    model = model.copy(
                        text = text,
                        spans = model.spans.mapNotNull { span ->
                            val start = span.start.coerceAtMost(text.length)
                            val end = span.end.coerceAtMost(text.length)
                            if (start < end) span.copy(start = start, end = end) else null
                        }
                    )
                    onModelChange(model)
                }
            },
            visualTransformation = VisualTransformation { text ->
                TransformedText(toAnnotatedString(text.text, model), OffsetMapping.Identity)
            },
            supportingText = {
                Text("${value.text.length}/${InputLimits.RICH_NOTE_MAX_LENGTH}")
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rich-text-input")
        )
    }
}

private fun toAnnotatedString(text: String, model: RichTextModel): AnnotatedString =
    buildAnnotatedString {
        append(text)
        model.spans.forEach { span ->
            val start = span.start.coerceIn(0, text.length)
            val end = span.end.coerceIn(0, text.length)
            if (start >= end) return@forEach
            addStyle(
                SpanStyle(
                    fontWeight = if (span.bold) FontWeight.Bold else null,
                    fontSize = when (span.size) {
                        RichTextSize.SMALL -> 12.sp
                        RichTextSize.STANDARD -> 16.sp
                        RichTextSize.LARGE -> 22.sp
                        null -> TextUnit.Unspecified
                    },
                    color = span.color?.let(::hexColor) ?: Color.Unspecified
                ),
                start,
                end
            )
        }
    }

private fun hexColor(hex: String): Color {
    val parsed = android.graphics.Color.parseColor(hex)
    return Color(
        red = android.graphics.Color.red(parsed),
        green = android.graphics.Color.green(parsed),
        blue = android.graphics.Color.blue(parsed)
    )
}
