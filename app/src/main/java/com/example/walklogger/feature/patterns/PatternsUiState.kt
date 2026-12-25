package com.example.walklogger.feature.patterns

import com.example.walklogger.core.model.BehaviourShare
import com.example.walklogger.core.model.HealthSummary
import com.example.walklogger.core.model.RatingGroups
import com.example.walklogger.core.model.RatingPoint
import com.example.walklogger.core.model.RatingTrend
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.model.WalkStats

data class PatternsUiState(
    val filter: WalkFilter = WalkFilter(),
    val filterOptions: PatternsFilterOptions = PatternsFilterOptions(),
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
    val comparison: StatsComparison?,
    val ratingTrend: RatingTrend,
    /** The rated walks in the period that the filter leaves out. */
    val otherRatings: List<RatingPoint> = emptyList(),
    /** Null while a filter is in use, since it has already singled out some of the groups. */
    val ratingGroups: RatingGroups? = null,
    val behaviours: List<BehaviourShare> = emptyList(),
    val health: HealthSummary,
)

/** What the walks' numbers are held against. */
sealed interface StatsComparison {
    /** The equally long period before, which has at least one walk. */
    data class PreviousPeriod(val stats: WalkStats) : StatsComparison

    /** Every walk in the period, while a filter picks out some of them. */
    data class AllInPeriod(val stats: WalkStats) : StatsComparison
}
