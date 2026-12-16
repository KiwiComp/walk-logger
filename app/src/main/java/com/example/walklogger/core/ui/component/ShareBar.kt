package com.example.walklogger.core.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

private val DefaultHeight = 6.dp

/** A rail filled up to [share], from 0 to 1. Silent in TalkBack, so the number belongs in the text beside it. */
@Composable
fun ShareBar(share: Float, modifier: Modifier = Modifier, height: Dp = DefaultHeight) {
    val railColor = AppTheme.colors.rail
    val fillColor = AppTheme.colors.action
    Canvas(modifier.fillMaxWidth().height(height)) {
        val y = size.height / 2
        val stroke = size.height
        // Round caps reach half a stroke past each end, so the line is inset to stay inside the text edge.
        val start = stroke / 2
        val end = size.width - stroke / 2
        drawLine(railColor, Offset(start, y), Offset(end, y), stroke, StrokeCap.Round)
        drawLine(
            fillColor,
            Offset(start, y),
            Offset(start + (end - start) * share, y),
            stroke,
            StrokeCap.Round,
        )
    }
}

@PreviewLightDark
@Composable
private fun ShareBarPreview() {
    WalkLoggerTheme { ShareBar(share = 0.7f) }
}
