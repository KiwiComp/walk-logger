package com.example.walklogger.feature.patterns.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.walklogger.R
import com.example.walklogger.core.model.Equipment
import com.example.walklogger.core.model.Precipitation
import com.example.walklogger.core.model.TemperatureRange
import com.example.walklogger.core.model.TimeOfDay
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.ui.component.AppButton
import com.example.walklogger.core.ui.component.RatingCell
import com.example.walklogger.core.ui.component.SelectableChip
import com.example.walklogger.core.ui.component.SelectableChipSize
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme
import com.example.walklogger.feature.patterns.PatternsFilterOptions
import com.example.walklogger.feature.patterns.preview.PatternsPreviewData
import kotlinx.coroutines.launch

/** Every filter but the period. A choice applies at once, so [walkCount] follows along. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FilterSheet(
    criteria: Set<WalkCriterion>,
    options: PatternsFilterOptions,
    walkCount: Int,
    onToggle: (WalkCriterion) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        containerColor = AppTheme.colors.card,
        contentColor = AppTheme.colors.content,
        dragHandle = { BottomSheetDefaults.DragHandle(color = AppTheme.colors.dashed) },
    ) {
        FilterSheetContent(
            criteria = criteria,
            options = options,
            walkCount = walkCount,
            onToggle = onToggle,
            onClear = onClear,
            onShowWalks = {
                scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
            },
        )
    }
}

@Composable
private fun FilterSheetContent(
    criteria: Set<WalkCriterion>,
    options: PatternsFilterOptions,
    walkCount: Int,
    onToggle: (WalkCriterion) -> Unit,
    onClear: () -> Unit,
    onShowWalks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SheetHeader(canClear = criteria.isNotEmpty(), onClear = onClear)
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.lg)
                .padding(top = AppSpacing.sm, bottom = AppSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xl),
        ) {
            FilterGroup(stringResource(R.string.patterns_filter_rating)) {
                RatingChoices(criteria = criteria, onToggle = onToggle)
            }
            options.groups().forEach { (title, choices) ->
                FilterGroup(title) {
                    SelectableChip(
                        items = choices,
                        isSelected = { it in criteria },
                        label = { it.label() },
                        onToggle = onToggle,
                        size = SelectableChipSize.Compact,
                    )
                }
            }
        }
        HorizontalDivider(color = AppTheme.colors.outline)
        AppButton(
            text = pluralStringResource(R.plurals.patterns_show_walks, walkCount, walkCount),
            onClick = onShowWalks,
            modifier = Modifier.padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md),
        )
    }
}

/** The groups shown as chips, in order; one the user has nothing logged for is left out. */
@Composable
private fun PatternsFilterOptions.groups(): List<Pair<String, List<WalkCriterion>>> = listOf(
    stringResource(R.string.new_walk_equipment) to
        Equipment.entries.map(WalkCriterion::WithEquipment),
    stringResource(R.string.patterns_filter_time_of_day) to
        TimeOfDay.entries.map(WalkCriterion::StartedIn),
    stringResource(R.string.log_past_walk_handler) to handlers.map(WalkCriterion::WalkedBy),
    stringResource(R.string.log_past_walk_weather) to
        Precipitation.entries.map(WalkCriterion::WithPrecipitation) +
        TemperatureRange.entries.map(WalkCriterion::WithTemperature),
    stringResource(R.string.patterns_filter_behaviour) to
        behaviourIssues.map(WalkCriterion::WithBehaviour),
    stringResource(R.string.patterns_filter_health) to
        medicalConcerns.map(WalkCriterion::WithConcern),
    stringResource(R.string.log_past_walk_stool) to listOf(WalkCriterion.UnusualStoolColour),
).filter { (_, choices) -> choices.isNotEmpty() }

@Composable
private fun SheetHeader(canClear: Boolean, onClear: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.lg)
            .padding(bottom = AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.patterns_filter_title),
            style = MaterialTheme.typography.headlineMedium,
            color = AppTheme.colors.content,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (canClear) {
            Text(
                text = stringResource(R.string.form_section_clear),
                style = MaterialTheme.typography.titleSmall,
                color = AppTheme.colors.action,
                modifier = Modifier
                    .clickable(role = Role.Button, onClick = onClear)
                    .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            )
        }
    }
}

@Composable
private fun FilterGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = AppTheme.colors.content,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

@Composable
private fun RatingChoices(criteria: Set<WalkCriterion>, onToggle: (WalkCriterion) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Walk.RATING_RANGE.map(WalkCriterion::Rated).forEach { criterion ->
            val isSelected = criterion in criteria
            RatingCell(
                rating = criterion.rating,
                isSelected = isSelected,
                modifier = Modifier.weight(1f).toggleable(
                    value = isSelected,
                    role = Role.Checkbox,
                    onValueChange = { onToggle(criterion) },
                ),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun FilterSheetContentPreview() {
    WalkLoggerTheme {
        FilterSheetContent(
            criteria = PatternsPreviewData.filteredUiState.filter.criteria,
            options = PatternsPreviewData.filterOptions,
            walkCount = 7,
            onToggle = {},
            onClear = {},
            onShowWalks = {},
            modifier = Modifier.background(AppTheme.colors.card),
        )
    }
}
