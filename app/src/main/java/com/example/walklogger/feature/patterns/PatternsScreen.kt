package com.example.walklogger.feature.patterns

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.walklogger.R
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.ui.component.DogBadge
import com.example.walklogger.core.ui.component.EmptyTabContent
import com.example.walklogger.core.ui.component.WalkLoggerHeader
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme
import com.example.walklogger.feature.patterns.component.ActiveFilterRow
import com.example.walklogger.feature.patterns.component.BehaviourCard
import com.example.walklogger.feature.patterns.component.BetterWalksCard
import com.example.walklogger.feature.patterns.component.FilterSheet
import com.example.walklogger.feature.patterns.component.HealthCard
import com.example.walklogger.feature.patterns.component.MoodCard
import com.example.walklogger.feature.patterns.component.PatternsToolbar
import com.example.walklogger.feature.patterns.component.RatingChart
import com.example.walklogger.feature.patterns.component.StatTiles
import com.example.walklogger.feature.patterns.preview.PatternsPreviewData

@Composable
fun PatternsRoute(
    onOpenWalks: (WalkFilter, WalkCriterion) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PatternsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PatternsScreen(
        uiState = uiState,
        onFilterChange = viewModel::setFilter,
        onOpenWalks = { onOpenWalks(uiState.filter, it) },
        modifier = modifier,
    )
}

@Composable
fun PatternsScreen(
    uiState: PatternsUiState,
    onFilterChange: (WalkFilter) -> Unit,
    onOpenWalks: (WalkCriterion) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFilterSheetOpen by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxSize()) {
        WalkLoggerHeader(
            title = stringResource(R.string.patterns_title),
            actions = {
                DogBadge(name = uiState.activeDogName, isDeleted = uiState.isActiveDogDeleted)
            },
        )
        when {
            uiState.overview == null -> Unit

            uiState.activeDogName == null ->
                EmptyTabContent(message = stringResource(R.string.patterns_no_dog))

            !uiState.hasWalks ->
                EmptyTabContent(message = stringResource(R.string.patterns_no_walks))

            uiState.overview.stats.walkCount == 0 -> {
                FilterControls(
                    filter = uiState.filter,
                    onFilterChange = onFilterChange,
                    onOpenFilters = { isFilterSheetOpen = true },
                    modifier = Modifier.padding(horizontal = AppSpacing.lg),
                )
                NoWalksFound(
                    comparison = uiState.overview.comparison,
                    onClearFilters = { onFilterChange(uiState.filter.withoutCriteria()) },
                )
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.lg)
                    .padding(bottom = AppSpacing.xxl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                FilterControls(
                    filter = uiState.filter,
                    onFilterChange = onFilterChange,
                    onOpenFilters = { isFilterSheetOpen = true },
                )
                StatTiles(
                    stats = uiState.overview.stats,
                    comparison = uiState.overview.comparison,
                )
                RatingChart(
                    trend = uiState.overview.ratingTrend,
                    otherRatings = uiState.overview.otherRatings,
                    isFiltered = uiState.filter.criteria.isNotEmpty(),
                )
                uiState.overview.ratingGroups?.let { BetterWalksCard(groups = it) }
                BehaviourCard(
                    behaviours = uiState.overview.behaviours,
                    walkCount = uiState.overview.stats.walkCount,
                    isFiltered = uiState.filter.criteria.isNotEmpty(),
                    onBehaviourClick = { onOpenWalks(WalkCriterion.WithBehaviour(it)) },
                )
                MoodCard(
                    stats = uiState.overview.stats,
                    comparison = uiState.overview.comparison,
                    period = uiState.filter.period,
                )
                HealthCard(
                    health = uiState.overview.health,
                    isFiltered = uiState.filter.criteria.isNotEmpty(),
                    today = uiState.overview.ratingTrend.lastDay,
                    onConcernClick = { onOpenWalks(WalkCriterion.WithConcern(it)) },
                )
            }
        }
    }
    if (isFilterSheetOpen && uiState.overview != null) {
        FilterSheet(
            criteria = uiState.filter.criteria,
            options = uiState.filterOptions,
            walkCount = uiState.overview.stats.walkCount,
            onToggle = { onFilterChange(uiState.filter.toggle(it)) },
            onClear = { onFilterChange(uiState.filter.withoutCriteria()) },
            onDismiss = { isFilterSheetOpen = false },
        )
    }
}

@Composable
private fun FilterControls(
    filter: WalkFilter,
    onFilterChange: (WalkFilter) -> Unit,
    onOpenFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        PatternsToolbar(
            period = filter.period,
            filterCount = filter.criteria.size,
            onPeriodSelect = { onFilterChange(filter.copy(period = it)) },
            onOpenFilters = onOpenFilters,
        )
        if (filter.criteria.isNotEmpty()) {
            ActiveFilterRow(
                criteria = filter.criteria,
                onRemove = { onFilterChange(filter.toggle(it)) },
                onClear = { onFilterChange(filter.withoutCriteria()) },
            )
        }
    }
}

/** Offers to clear the filters only when that would bring walks back. */
@Composable
private fun NoWalksFound(comparison: StatsComparison?, onClearFilters: () -> Unit) {
    if (comparison is StatsComparison.AllInPeriod && comparison.stats.walkCount > 0) {
        EmptyTabContent(
            message = stringResource(R.string.patterns_no_matches),
            actionLabel = stringResource(R.string.patterns_filter_clear_all),
            onAction = onClearFilters,
        )
    } else {
        EmptyTabContent(message = stringResource(R.string.patterns_no_walks_in_period))
    }
}

@PreviewLightDark
@Composable
private fun PatternsScreenPreview() {
    PreviewScreen(PatternsPreviewData.uiState)
}

@PreviewLightDark
@Composable
private fun PatternsScreenFilteredPreview() {
    PreviewScreen(PatternsPreviewData.filteredUiState)
}

@Preview(showBackground = true)
@Composable
private fun PatternsScreenNoMatchesPreview() {
    PreviewScreen(PatternsPreviewData.noMatchesUiState)
}

@Preview(showBackground = true)
@Composable
private fun PatternsScreenEmptyPeriodPreview() {
    PreviewScreen(PatternsPreviewData.emptyPeriodUiState)
}

@Preview(showBackground = true)
@Composable
private fun PatternsScreenNoWalksPreview() {
    PreviewScreen(PatternsPreviewData.noWalksUiState)
}

@Preview(showBackground = true)
@Composable
private fun PatternsScreenNoDogPreview() {
    PreviewScreen(PatternsPreviewData.noDogUiState)
}

@Composable
private fun PreviewScreen(uiState: PatternsUiState) {
    WalkLoggerTheme {
        PatternsScreen(
            uiState = uiState,
            onFilterChange = {},
            onOpenWalks = {},
            modifier = Modifier.background(AppTheme.colors.background),
        )
    }
}
