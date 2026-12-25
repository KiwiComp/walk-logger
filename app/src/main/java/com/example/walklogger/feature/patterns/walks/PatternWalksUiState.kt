package com.example.walklogger.feature.patterns.walks

import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.ui.component.TimelineWalk
import java.time.LocalDate

data class PatternWalksUiState(
    val filter: WalkFilter,
    val criterion: WalkCriterion,
    /** Newest first; null until the walks have loaded. */
    val days: List<PatternWalksDayUiState>? = null,
)

data class PatternWalksDayUiState(
    val date: LocalDate,
    val isToday: Boolean,
    val showsYear: Boolean,
    val walks: List<TimelineWalk>,
)
