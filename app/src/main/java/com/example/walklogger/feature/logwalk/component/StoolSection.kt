package com.example.walklogger.feature.logwalk.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.walklogger.R
import com.example.walklogger.core.model.Stool
import com.example.walklogger.core.model.StoolAnswer
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolQuantity
import com.example.walklogger.core.model.StoolSpecialCase
import com.example.walklogger.core.model.StoolTexture
import com.example.walklogger.core.ui.component.SegmentedToggle
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

/**
 * "Stool" form section. It is never folded away: [stool] stays null until the handler actively picks
 * Yes or No, and Clear returns it to null. The stools only show after Yes; the chevron folds them into
 * summary lines and opens them again.
 */
@Composable
internal fun StoolSection(
    stool: StoolAnswer?,
    onPassedSelect: (Boolean) -> Unit,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit,
    onQuantitySelect: (Int, StoolQuantity) -> Unit,
    onTextureToggle: (Int, StoolTexture) -> Unit,
    onColourToggle: (Int, StoolColour) -> Unit,
    onSpecialCaseToggle: (Int, StoolSpecialCase) -> Unit,
    onClear: () -> Unit,
    expanded: Boolean,
    onFold: () -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val passed = stool?.passed == true
    FormSection(
        label = stringResource(R.string.log_past_walk_stool),
        actionLabel = if (stool != null) stringResource(R.string.form_section_clear) else null,
        onAction = onClear,
        onToggle = if (passed) {
            if (expanded) onFold else onExpand
        } else {
            null
        },
        chevronUp = expanded,
        modifier = modifier,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            SegmentedToggle(
                options = listOf(true, false),
                selected = stool?.passed,
                onSelect = onPassedSelect,
                label = {
                    stringResource(if (it) R.string.stool_passed_yes else R.string.stool_passed_no)
                },
            )
            AnimatedVisibility(visible = passed) {
                StoolEntries(
                    stools = stool?.stools.orEmpty(),
                    expanded = expanded,
                    onExpand = onExpand,
                    onAdd = onAdd,
                    onRemove = onRemove,
                    onQuantitySelect = onQuantitySelect,
                    onTextureToggle = onTextureToggle,
                    onColourToggle = onColourToggle,
                    onSpecialCaseToggle = onSpecialCaseToggle,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StoolSectionPreview() {
    WalkLoggerTheme {
        StoolSection(
            stool = StoolAnswer(
                stools = listOf(
                    Stool(quantity = StoolQuantity.NORMAL, textures = listOf(StoolTexture.FIRM)),
                ),
            ),
            onPassedSelect = {},
            onAdd = {},
            onRemove = {},
            onQuantitySelect = { _, _ -> },
            onTextureToggle = { _, _ -> },
            onColourToggle = { _, _ -> },
            onSpecialCaseToggle = { _, _ -> },
            onClear = {},
            expanded = true,
            onFold = {},
            onExpand = {},
            modifier = Modifier.padding(AppSpacing.lg),
        )
    }
}
