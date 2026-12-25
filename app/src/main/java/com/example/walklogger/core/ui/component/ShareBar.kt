package com.example.walklogger.core.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

private val DefaultHeight = 6.dp
private val MarkerWidth = 2.dp

/** Keeps the marker apart from a fill of the same colour. */
private val MarkerEdge = 1.dp

/** How far the marker reaches past the bar, above and below. */
private val MarkerOverhang = 4.dp

/**
 * A rail filled up to [share], from 0 to 1, or left empty when it is null. [marker] puts a line across it
 * at another share to compare with. Silent in TalkBack, so the numbers belong in the text beside it.
 */
@Composable
fun ShareBar(
    share: Float?,
    modifier: Modifier = Modifier,
    height: Dp = DefaultHeight,
    color: Color = AppTheme.colors.action,
    marker: Float? = null,
) {
    val railColor = AppTheme.colors.rail
    val markerColor = AppTheme.colors.content
    val markerEdgeColor = AppTheme.colors.card
    Canvas(modifier.fillMaxWidth().height(height)) {
        val y = size.height / 2
        val stroke = size.height
        // Round caps reach half a stroke past each end, so the line is inset to stay inside the text edge.
        val start = stroke / 2
        val end = size.width - stroke / 2
        drawLine(railColor, Offset(start, y), Offset(end, y), stroke, StrokeCap.Round)
        if (share != null) {
            drawLine(
                color,
                Offset(start, y),
                Offset(start + (end - start) * share, y),
                stroke,
                StrokeCap.Round,
            )
        }
        if (marker != null) {
            val x = start + (end - start) * marker
            val top = Offset(x, -MarkerOverhang.toPx())
            val bottom = Offset(x, size.height + MarkerOverhang.toPx())
            drawLine(markerEdgeColor, top, bottom, (MarkerWidth + MarkerEdge * 2).toPx())
            drawLine(markerColor, top, bottom, MarkerWidth.toPx())
        }
    }
}

@PreviewLightDark
@Composable
private fun ShareBarPreview() {
    WalkLoggerTheme { ShareBar(share = 0.7f, marker = 0.4f) }
}
