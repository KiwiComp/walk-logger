package com.example.walklogger.feature.patterns.walks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.model.groupByStartDate
import com.example.walklogger.core.model.inPeriod
import com.example.walklogger.core.model.matching
import com.example.walklogger.core.model.needsYear
import com.example.walklogger.core.ui.component.toTimelineWalk
import com.example.walklogger.domain.ObserveWalkHistoryUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel(assistedFactory = PatternWalksViewModel.Factory::class)
class PatternWalksViewModel @AssistedInject constructor(
    @Assisted private val filter: WalkFilter,
    @Assisted private val criterion: WalkCriterion,
    observeWalkHistory: ObserveWalkHistoryUseCase,
    private val clock: Clock,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(filter: WalkFilter, criterion: WalkCriterion): PatternWalksViewModel
    }

    val uiState: StateFlow<PatternWalksUiState> =
        observeWalkHistory()
            .map { PatternWalksUiState(filter, criterion, days = it.toDays()) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = PatternWalksUiState(filter, criterion),
            )

    /**
     * [criterion] is matched on its own: in the filter it would be an alternative to others of its type.
     * The walks have no distance, as that would read every route in a list that can span the whole history.
     */
    private fun List<Walk>.toDays(): List<PatternWalksDayUiState> {
        val today = LocalDate.now(clock)
        return inPeriod(filter.period, today, clock.zone)
            .matching(filter.criteria, clock.zone)
            .matching(setOf(criterion), clock.zone)
            .groupByStartDate(clock.zone)
            .map { (date, walks) ->
                PatternWalksDayUiState(
                    date = date,
                    isToday = date == today,
                    showsYear = date.needsYear(today),
                    walks = walks.map { it.toTimelineWalk(clock.zone) },
                )
            }
            .sortedByDescending { it.date }
    }
}
