package com.example.walklogger.core.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.ui.theme.AppSize
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

/** Label size of a [SelectableChip]; the chips themselves keep the same height. */
enum class SelectableChipSize {
    /** Bold title text for primary choices such as handlers. */
    Regular,

    /** Body-small text for dense rows such as the behavioural issues. */
    Compact,
}

/**
 * [items], any number of which can be selected, laid out as wrapping pills. With [addLabel] they end
 * with a dashed pill for adding another item. Selection is decided per item by [isSelected], so callers can key it on a name or an id.
 * [showPlus] marks unselected pills with a "+", for lists where selecting means adding something to the walk.
 */
@Composable
fun <T> SelectableChip(
    items: List<T>,
    isSelected: (T) -> Boolean,
    label: @Composable (T) -> String,
    onToggle: (T) -> Unit,
    modifier: Modifier = Modifier,
    addLabel: String? = null,
    onAdd: () -> Unit = {},
    size: SelectableChipSize = SelectableChipSize.Regular,
    showPlus: Boolean = false,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        items.forEach { item ->
            val selected = isSelected(item)
            PillChip(
                text = label(item),
                isSelected = selected,
                textStyle = size.textStyle(),
                showPlus = showPlus && !selected,
                modifier = Modifier.toggleable(
                    value = selected,
                    role = Role.Checkbox,
                    onValueChange = { onToggle(item) },
                ),
            )
        }
        if (addLabel != null) AddChip(text = addLabel, onClick = onAdd, chipSize = size)
    }
}

@Composable
private fun AddChip(text: String, onClick: () -> Unit, chipSize: SelectableChipSize) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
    val outlineColor = AppTheme.colors.dashed
    Box(
        modifier = Modifier
            .height(AppSize.chipHeight)
            .clip(CircleShape)
            .drawBehind {
                drawOutline(
                    color = outlineColor,
                    outline = CircleShape.createOutline(size, layoutDirection, this),
                    style = Stroke(width = 3f, pathEffect = dash),
                )
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = AppSpacing.lg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = chipSize.textStyle(),
            color = AppTheme.colors.contentSecondary,
        )
    }
}

@Composable
private fun SelectableChipSize.textStyle() = when (this) {
    SelectableChipSize.Regular -> MaterialTheme.typography.titleSmall
    SelectableChipSize.Compact -> MaterialTheme.typography.bodyMedium
}

@Preview(showBackground = true)
@Composable
private fun SelectableChipPreview() {
    WalkLoggerTheme {
        Column(modifier = Modifier.padding(AppSpacing.lg)) {
            SelectableChip(
                items = listOf("Anna", "Jonas", "Elin"),
                isSelected = { it in setOf("Anna", "Jonas") },
                label = { it },
                onToggle = {},
                addLabel = "+ Someone else",
                onAdd = {},
            )
            SelectableChip(
                items = listOf(
                    BehaviourIssue(1, "Pulling", key = "pulling"),
                    BehaviourIssue(2, "Digging"),
                ),
                isSelected = { it.id == 1L },
                label = { it.label() },
                onToggle = {},
                addLabel = "Other…",
                onAdd = {},
                showPlus = true,
                modifier = Modifier.padding(top = AppSpacing.lg),
                size = SelectableChipSize.Compact,
            )
        }
    }
}
