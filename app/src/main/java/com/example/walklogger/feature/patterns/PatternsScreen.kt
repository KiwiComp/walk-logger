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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.walklogger.R
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.ui.component.DogBadge
import com.example.walklogger.core.ui.component.EmptyTabContent
import com.example.walklogger.core.ui.component.WalkLoggerHeader
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme
import com.example.walklogger.feature.patterns.component.PatternsToolbar
import com.example.walklogger.feature.patterns.component.RatingChart
import com.example.walklogger.feature.patterns.component.StatTiles
import com.example.walklogger.feature.patterns.preview.PatternsPreviewData

@Composable
fun PatternsRoute(modifier: Modifier = Modifier, viewModel: PatternsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PatternsScreen(uiState = uiState, onFilterChange = viewModel::setFilter, modifier = modifier)
}

@Composable
fun PatternsScreen(
    uiState: PatternsUiState,
    onFilterChange: (WalkFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                PatternsToolbar(
                    period = uiState.filter.period,
                    onPeriodSelect = { onFilterChange(uiState.filter.copy(period = it)) },
                    onOpenFilters = {},
                    modifier = Modifier.padding(horizontal = AppSpacing.lg),
                )
                EmptyTabContent(message = stringResource(R.string.patterns_no_walks_in_period))
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.lg)
                    .padding(bottom = AppSpacing.xxl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                PatternsToolbar(
                    period = uiState.filter.period,
                    onPeriodSelect = { onFilterChange(uiState.filter.copy(period = it)) },
                    onOpenFilters = {},
                )
                StatTiles(
                    stats = uiState.overview.stats,
                    previous = uiState.overview.previousStats,
                )
                RatingChart(trend = uiState.overview.ratingTrend)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PatternsScreenPreview() {
    PreviewScreen(PatternsPreviewData.uiState)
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
            modifier = Modifier.background(AppTheme.colors.background),
        )
    }
}
