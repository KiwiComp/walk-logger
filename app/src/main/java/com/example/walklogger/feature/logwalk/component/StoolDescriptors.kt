package com.example.walklogger.feature.logwalk.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.walklogger.R
import com.example.walklogger.core.model.Stool
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolQuantity
import com.example.walklogger.core.model.StoolSpecialCase
import com.example.walklogger.core.model.StoolTexture
import com.example.walklogger.core.ui.component.labelRes
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

/** Amount, texture, colour and special case rows describing one [stool]. */
@Composable
internal fun StoolDescriptors(
    stool: Stool?,
    onQuantitySelect: (StoolQuantity) -> Unit,
    onTextureToggle: (StoolTexture) -> Unit,
    onColourToggle: (StoolColour) -> Unit,
    onSpecialCaseToggle: (StoolSpecialCase) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        DescriptorRow(label = stringResource(R.string.stool_quantity)) {
            StepPicker(
                options = StoolQuantity.entries,
                isSelected = { it == stool?.quantity },
                onClick = onQuantitySelect,
                label = { it.sliderLabelRes?.let { res -> stringResource(res) } },
                description = { stringResource(it.sliderDescriptionRes ?: it.labelRes) },
                singleChoice = true,
            )
        }
        DescriptorRow(label = stringResource(R.string.stool_texture)) {
            StepPicker(
                options = StoolTexture.entries,
                isSelected = { it in stool?.textures.orEmpty() },
                onClick = onTextureToggle,
                label = { stringResource(it.labelRes) },
            )
        }
        DescriptorRow(label = stringResource(R.string.stool_colour)) {
            StoolSwatchPicker(
                options = StoolColour.entries,
                selected = stool?.colours.orEmpty(),
                onToggle = onColourToggle,
                label = { stringResource(it.labelRes) },
                swatch = { colour, size -> StoolSwatch(colour = colour, size = size) },
            )
        }
        DescriptorRow(label = stringResource(R.string.stool_special_cases)) {
            StoolSwatchPicker(
                options = StoolSpecialCase.entries,
                selected = stool?.specialCases.orEmpty(),
                onToggle = onSpecialCaseToggle,
                label = { stringResource(it.labelRes) },
                swatch = { specialCase, size ->
                    StoolSwatch(specialCase = specialCase, size = size)
                },
            )
        }
    }
}

@Composable
private fun DescriptorRow(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = AppTheme.colors.contentMuted,
        )
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun StoolDescriptorsPreview() {
    WalkLoggerTheme {
        StoolDescriptors(
            stool = Stool(
                quantity = StoolQuantity.SMALL_NORMAL,
                textures = listOf(StoolTexture.FIRM, StoolTexture.SOFT),
                colours = listOf(StoolColour.MEDIUM_BROWN),
                specialCases = listOf(StoolSpecialCase.MUCUS),
            ),
            onQuantitySelect = {},
            onTextureToggle = {},
            onColourToggle = {},
            onSpecialCaseToggle = {},
            modifier = Modifier.padding(AppSpacing.lg),
        )
    }
}
