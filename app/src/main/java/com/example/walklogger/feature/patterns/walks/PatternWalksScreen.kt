package com.example.walklogger.feature.patterns.walks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.walklogger.R
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.ui.component.DayWalks
import com.example.walklogger.core.ui.component.EmptyTabContent
import com.example.walklogger.core.ui.component.HeaderIconButton
import com.example.walklogger.core.ui.component.WalkLoggerHeader
import com.example.walklogger.core.ui.component.dayTitle
import com.example.walklogger.core.ui.theme.AppRadius
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme
import com.example.walklogger.feature.patterns.component.label
import com.example.walklogger.feature.patterns.preview.PatternsPreviewData

@Composable
fun PatternWalksRoute(
    filter: WalkFilter,
    criterion: WalkCriterion,
    onBack: () -> Unit,
    onOpenWalk: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PatternWalksViewModel =
        hiltViewModel<PatternWalksViewModel, PatternWalksViewModel.Factory> {
            it.create(filter, criterion)
        },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PatternWalksScreen(
        uiState = uiState,
        onBack = onBack,
        onWalkClick = onOpenWalk,
        modifier = modifier,
    )
}

@Composable
fun PatternWalksScreen(
    uiState: PatternWalksUiState,
    onBack: () -> Unit,
    onWalkClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        WalkLoggerHeader(
            title = uiState.criterion.label(),
            subtitle = uiState.days?.let { days ->
                selectionLabel(walkCount = days.sumOf { it.walks.size }, filter = uiState.filter)
            },
            navigationIcon = {
                HeaderIconButton(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.back),
                    onClick = onBack,
                )
            },
        )
        when {
            uiState.days == null -> Unit

            uiState.days.isEmpty() ->
                EmptyTabContent(message = stringResource(R.string.patterns_walks_empty))

            else -> DayList(days = uiState.days, onWalkClick = onWalkClick)
        }
    }
}

@Composable
private fun DayList(days: List<PatternWalksDayUiState>, onWalkClick: (Long) -> Unit) {
    val shape = RoundedCornerShape(topStart = AppRadius.xl, topEnd = AppRadius.xl)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(AppTheme.colors.card),
        contentPadding = PaddingValues(horizontal = AppSpacing.lg, vertical = AppSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxxl),
    ) {
        items(days, key = { it.date.toEpochDay() }) { day ->
            DayWalks(
                title = dayTitle(day.date, isToday = day.isToday, showsYear = day.showsYear),
                summary = null,
                walks = day.walks,
                onWalkClick = onWalkClick,
            )
        }
    }
}

/** "7 walks · 30 d · Harness · Morning": how many there are and what picked them out. */
@Composable
private fun selectionLabel(walkCount: Int, filter: WalkFilter): String {
    val count = pluralStringResource(R.plurals.walk_count, walkCount, walkCount)
    val criteria = filter.criteria.map { it.label() }
    return (listOf(count, filter.period.label()) + criteria).joinToString(" · ")
}

@PreviewLightDark
@Composable
private fun PatternWalksScreenPreview() {
    WalkLoggerTheme {
        PatternWalksScreen(
            uiState = PatternsPreviewData.patternWalksUiState,
            onBack = {},
            onWalkClick = {},
            modifier = Modifier.background(AppTheme.colors.background),
        )
    }
}

@PreviewLightDark
@Composable
private fun PatternWalksScreenEmptyPreview() {
    WalkLoggerTheme {
        PatternWalksScreen(
            uiState = PatternsPreviewData.patternWalksUiState.copy(days = emptyList()),
            onBack = {},
            onWalkClick = {},
            modifier = Modifier.background(AppTheme.colors.background),
        )
    }
}
