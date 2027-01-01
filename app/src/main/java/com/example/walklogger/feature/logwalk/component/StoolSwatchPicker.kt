package com.example.walklogger.feature.logwalk.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.ui.theme.AppSize
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

private const val SWATCHES_PER_ROW = 5
private val RingWidth = 2.dp
private val RingGap = 3.dp

/**
 * [options] as round swatches in five fixed columns. Every selected one is ringed and ticked, and any number can be
 * selected. [swatch] draws the sample at the given size.
 */
@Composable
internal fun <T> StoolSwatchPicker(
    options: List<T>,
    selected: List<T>,
    onToggle: (T) -> Unit,
    label: @Composable (T) -> String,
    swatch: @Composable (item: T, size: Dp) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        options.chunked(SWATCHES_PER_ROW).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                rowOptions.forEach { option ->
                    SwatchToggle(
                        isSelected = option in selected,
                        onToggle = { onToggle(option) },
                        name = label(option),
                        swatch = { size -> swatch(option, size) },
                    )
                }
                // Keeps the swatches of a short row in the same columns as those of a full one.
                repeat(SWATCHES_PER_ROW - rowOptions.size) {
                    Spacer(Modifier.size(AppSize.chipHeight))
                }
            }
        }
    }
}

@Composable
private fun SwatchToggle(
    isSelected: Boolean,
    onToggle: () -> Unit,
    name: String,
    swatch: @Composable (size: Dp) -> Unit,
) {
    Box(
        modifier = Modifier
            .size(AppSize.chipHeight)
            .clip(CircleShape)
            .then(
                if (isSelected) {
                    Modifier.border(RingWidth, AppTheme.colors.action, CircleShape)
                } else {
                    Modifier
                },
            )
            .toggleable(
                value = isSelected,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        swatch(AppSize.chipHeight - (RingWidth + RingGap) * 2)
        if (isSelected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = AppTheme.colors.onAction,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StoolSwatchPickerPreview() {
    WalkLoggerTheme {
        StoolSwatchPicker(
            options = StoolColour.entries,
            selected = listOf(StoolColour.MEDIUM_BROWN, StoolColour.DARK_BROWN),
            onToggle = {},
            label = { "" },
            swatch = { colour, size -> StoolSwatch(colour = colour, size = size) },
            modifier = Modifier.padding(AppSpacing.lg),
        )
    }
}
