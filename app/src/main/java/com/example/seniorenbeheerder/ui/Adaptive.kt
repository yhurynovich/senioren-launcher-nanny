package com.example.seniorenbeheerder.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import kotlin.math.ceil

// Helpers for small phones and large text: decided from the space there is, not from the phone model.

/**
 * Text in the size of [style], or as much smaller as needed so that no word is broken in the middle and the
 * text takes at most [maxLines] lines. Texts next to each other in equal places (tabs) get one size when each
 * has all of them in [group].
 */
@Composable
fun FittedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    group: List<String> = emptyList()
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier.then(remember(text, style, measurer, density) { TextIntrinsics(text, style, measurer) })) {
        val width = constraints.maxWidth
        val fitted = remember(text, group, style, width, maxLines, density, measurer) {
            FIT_SCALES.map { style.scaled(it) }.firstOrNull { s ->
                (group + text).all {
                    val layout = measurer.measure(it, s, constraints = Constraints(maxWidth = width))
                    layout.widestWord() <= width && layout.lineCount <= maxLines
                }
            } ?: style.scaled(FIT_SCALES.last())
        }
        Text(text, style = fitted, color = color, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    }
}

/** BoxWithConstraints can't say how wide it wants to be ([ButtonGrid] asks): answer with the full-size text. */
private class TextIntrinsics(private val text: String, private val style: TextStyle, private val measurer: TextMeasurer) : LayoutModifier {
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
    private fun size(width: Int) = measurer.measure(text, style, constraints = Constraints(maxWidth = width)).size
    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int) = size(Constraints.Infinity).width
    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int) =
        ceil(measurer.measure(text, style).widestWord()).toInt()
    override fun IntrinsicMeasureScope.maxIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int) = size(width).height
    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int) = size(width).height
}

/** The width of the longest part that can only be broken in the middle of a word. */
private fun TextLayoutResult.widestWord(): Float = multiParagraph.intrinsics.minIntrinsicWidth

private val FIT_SCALES = (20 downTo 8).map { it / 20f }

private fun TextStyle.scaled(factor: Float): TextStyle = if (factor == 1f) this else copy(
    fontSize = if (fontSize.isSpecified) fontSize * factor else fontSize,
    lineHeight = if (lineHeight.isSpecified) lineHeight * factor else lineHeight
)

/**
 * Buttons next to each other in equal columns. When a label doesn't fit on one line that way, there are fewer
 * columns (4, then 2, then 1), so buttons go below each other instead of breaking their labels.
 */
@Composable
fun ButtonGrid(modifier: Modifier = Modifier, spacing: Dp = 8.dp, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        if (measurables.isEmpty()) return@Layout layout(constraints.minWidth, constraints.minHeight) {}
        val gap = spacing.roundToPx()
        val width = constraints.maxWidth
        val widest = measurables.maxOf { it.maxIntrinsicWidth(Constraints.Infinity) }
        fun columnWidth(columns: Int) = (width - gap * (columns - 1)) / columns
        var columns = measurables.size
        while (columns > 1 && columnWidth(columns) < widest) columns = (columns + 1) / 2

        val cell = columnWidth(columns).coerceAtLeast(0)
        val rows = measurables.map { it.measure(Constraints(minWidth = cell, maxWidth = cell)) }.chunked(columns)
        val heights = rows.map { row -> row.maxOf { it.height } }
        layout(width, heights.sum() + gap * (rows.size - 1)) {
            var y = 0
            rows.forEachIndexed { r, row ->
                row.forEachIndexed { c, button -> button.placeRelative(c * (cell + gap), y) }
                y += heights[r] + gap
            }
        }
    }
}
