package com.example.walklogger.feature.patterns

import com.example.walklogger.core.model.RatingTrend
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.model.WalkStats

data class PatternsUiState(
    val filter: WalkFilter = WalkFilter(),
    /** Null until the walks have loaded. */
    val overview: PatternsOverviewUiState? = null,
    /** Whether the dog has any walks at all, in the period or not. */
    val hasWalks: Boolean = false,
    /** Null until a dog has been registered. */
    val activeDogName: String? = null,
    val isActiveDogDeleted: Boolean = false,
)

data class PatternsOverviewUiState(
    val stats: WalkStats,
    /** Null when there is no earlier period with walks to compare with. */
    val previousStats: WalkStats?,
    val ratingTrend: RatingTrend,
)
