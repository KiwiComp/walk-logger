package com.example.walklogger.feature.logwalk.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.walklogger.R
import com.example.walklogger.core.model.Stool
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolQuantity
import com.example.walklogger.core.model.StoolSpecialCase
import com.example.walklogger.core.model.StoolTexture
import com.example.walklogger.core.ui.component.DashedButton
import com.example.walklogger.core.ui.component.PillButton
import com.example.walklogger.core.ui.component.PillButtonStyle
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

/**
 * The stools of a passed walk. Expanded, each stool gets its own description with a remove button and
 * there is an add button; folded, each stool is one summary line that opens them again.
 */
@Composable
internal fun StoolEntries(
    stools: List<Stool>,
    expanded: Boolean,
    onExpand: () -> Unit,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit,
    onQuantitySelect: (Int, StoolQuantity) -> Unit,
    onTextureToggle: (Int, StoolTexture) -> Unit,
    onColourToggle: (Int, StoolColour) -> Unit,
    onSpecialCaseToggle: (Int, StoolSpecialCase) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        if (expanded) {
            stools.forEachIndexed { index, stool ->
                StoolEntry(
                    title = stringResource(R.string.stool_entry_title, index + 1),
                    onRemove = { onRemove(index) },
                ) {
                    StoolDescriptors(
                        stool = stool,
                        onQuantitySelect = { onQuantitySelect(index, it) },
                        onTextureToggle = { onTextureToggle(index, it) },
                        onColourToggle = { onColourToggle(index, it) },
                        onSpecialCaseToggle = { onSpecialCaseToggle(index, it) },
                    )
                }
            }
            DashedButton(text = stringResource(R.string.stool_add), onClick = onAdd)
        } else {
            stools.forEach { StoolSummary(stool = it, onClick = onExpand) }
        }
    }
}

@Composable
private fun StoolEntry(title: String, onRemove: () -> Unit, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.xxl),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = AppTheme.colors.content,
                modifier = Modifier.weight(1f),
            )
            PillButton(
                text = stringResource(R.string.stool_remove),
                onClick = onRemove,
                style = PillButtonStyle.Outlined,
            )
        }
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun StoolEntriesPreview() {
    WalkLoggerTheme {
        StoolEntries(
            stools = listOf(
                Stool(quantity = StoolQuantity.NORMAL, textures = listOf(StoolTexture.FIRM)),
                Stool(colours = listOf(StoolColour.MEDIUM_BROWN)),
            ),
            expanded = true,
            onExpand = {},
            onAdd = {},
            onRemove = {},
            onQuantitySelect = { _, _ -> },
            onTextureToggle = { _, _ -> },
            onColourToggle = { _, _ -> },
            onSpecialCaseToggle = { _, _ -> },
            modifier = Modifier.padding(AppSpacing.lg),
        )
    }
}
