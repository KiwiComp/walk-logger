package com.example.walklogger.feature.patterns

import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.model.WalkPeriod
import com.example.walklogger.core.model.behaviourShares
import com.example.walklogger.core.model.healthSummary
import com.example.walklogger.core.model.inPeriod
import com.example.walklogger.core.model.inPeriodBefore
import com.example.walklogger.core.model.matching
import com.example.walklogger.core.model.ratingGroups
import com.example.walklogger.core.model.ratingTrend
import com.example.walklogger.core.model.startDate
import com.example.walklogger.core.model.stats
import java.time.LocalDate
import java.time.ZoneId

private const val BEHAVIOURS_SHOWN = 5

internal fun List<Walk>.toOverview(
    filter: WalkFilter,
    today: LocalDate,
    zone: ZoneId,
): PatternsOverviewUiState {
    val inPeriod = inPeriod(filter.period, today, zone)
    val firstDay = filter.period.firstDay(today)
        ?: inPeriod.minOfOrNull { it.startDate(zone) }
        ?: today
    val matching = inPeriod.matching(filter.criteria, zone)
    return PatternsOverviewUiState(
        stats = matching.stats(),
        comparison = if (filter.criteria.isEmpty()) {
            previousPeriod(filter.period, today, zone)
        } else {
            StatsComparison.AllInPeriod(inPeriod.stats())
        },
        ratingTrend = matching.ratingTrend(firstDay = firstDay, lastDay = today, zone = zone),
        otherRatings = (inPeriod - matching.toSet())
            .ratingTrend(firstDay = firstDay, lastDay = today, zone = zone)
            .walks,
        ratingGroups = if (filter.criteria.isEmpty()) inPeriod.ratingGroups(zone) else null,
        behaviours = matching.behaviourShares(
            all = inPeriod,
            limit = BEHAVIOURS_SHOWN,
            excluding = filter.criteria.filterIsInstance<WalkCriterion.WithBehaviour>()
                .singleOrNull()?.issue,
        ),
        health = matching.healthSummary(zone),
    )
}

private fun List<Walk>.previousPeriod(period: WalkPeriod, today: LocalDate, zone: ZoneId) =
    inPeriodBefore(period, today, zone)
        ?.takeIf { it.isNotEmpty() }
        ?.let { StatsComparison.PreviousPeriod(it.stats()) }
