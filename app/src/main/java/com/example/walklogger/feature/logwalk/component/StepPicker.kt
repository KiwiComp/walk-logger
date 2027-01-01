package com.example.walklogger.feature.logwalk.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.walklogger.core.model.StoolTexture
import com.example.walklogger.core.ui.component.labelRes
import com.example.walklogger.core.ui.theme.AppRadius
import com.example.walklogger.core.ui.theme.AppSize
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

private val TickHeight = 12.dp
private val TickWidth = 2.dp

/**
 * [options] as stops on a line, each selected one marked with a dot. A tap on a stop or its label calls
 * [onClick]; there is nothing to drag. With [singleChoice] the stops are announced as radio buttons,
 * otherwise as checkboxes. A stop whose [label] is null shows no text and needs a [description] for
 * screen readers. Needs at least two options.
 */
@Composable
internal fun <T> StepPicker(
    options: List<T>,
    isSelected: (T) -> Boolean,
    onClick: (T) -> Unit,
    label: @Composable (T) -> String?,
    modifier: Modifier = Modifier,
    description: @Composable (T) -> String = { label(it).orEmpty() },
    singleChoice: Boolean = false,
) {
    val colors = AppTheme.colors
    val labels = options.map { label(it).orEmpty() }
    Box(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.clearAndSetSemantics {}) {
            Canvas(Modifier.fillMaxWidth().height(AppSize.chipHeight)) {
                val y = size.height / 2
                val inset = ThumbSize.toPx() / 2
                val step = (size.width - 2 * inset) / options.lastIndex
                drawLine(
                    colors.rail,
                    Offset(inset, y),
                    Offset(size.width - inset, y),
                    TrackHeight.toPx(),
                    StrokeCap.Round,
                )
                options.forEachIndexed { index, option ->
                    val x = inset + step * index
                    if (isSelected(option)) {
                        drawCircle(colors.card, inset, Offset(x, y))
                        drawCircle(colors.action, inset - ThumbBorderWidth.toPx(), Offset(x, y))
                    } else {
                        drawTick(x, colors.dashed)
                    }
                }
            }
            StopLabels(labels = labels, color = colors.contentMuted)
        }
        Row(
            modifier = Modifier.matchParentSize()
                .padding(horizontal = ThumbSize / 2)
                .then(if (singleChoice) Modifier.selectableGroup() else Modifier),
        ) {
            options.forEachIndexed { index, option ->
                // The end stops sit on the edge, so only half of their area is inside the line.
                val name = description(option)
                val isEnd = index == 0 || index == options.lastIndex
                Box(
                    Modifier
                        .weight(if (isEnd) 1f else 2f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(AppRadius.md))
                        .then(
                            if (singleChoice) {
                                Modifier.selectable(
                                    selected = isSelected(option),
                                    role = Role.RadioButton,
                                    onClick = { onClick(option) },
                                )
                            } else {
                                Modifier.toggleable(
                                    value = isSelected(option),
                                    role = Role.Checkbox,
                                    onValueChange = { onClick(option) },
                                )
                            },
                        )
                        .semantics { contentDescription = name },
                )
            }
        }
    }
}

private fun DrawScope.drawTick(x: Float, color: Color) {
    val halfHeight = TickHeight.toPx() / 2
    drawLine(
        color,
        Offset(x, center.y - halfHeight),
        Offset(x, center.y + halfHeight),
        TickWidth.toPx(),
        StrokeCap.Round,
    )
}

@Preview(showBackground = true)
@Composable
private fun StepPickerPreview() {
    WalkLoggerTheme {
        StepPicker(
            options = StoolTexture.entries,
            isSelected = { it == StoolTexture.FIRM || it == StoolTexture.SOFT },
            onClick = {},
            label = { stringResource(it.labelRes) },
            modifier = Modifier.padding(AppSpacing.lg),
        )
    }
}
