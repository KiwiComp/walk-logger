package com.example.walklogger.feature.patterns

import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkPeriod
import com.example.walklogger.core.model.inPeriod
import com.example.walklogger.core.model.inPeriodBefore
import com.example.walklogger.core.model.ratingTrend
import com.example.walklogger.core.model.startDate
import com.example.walklogger.core.model.stats
import java.time.LocalDate
import java.time.ZoneId

internal fun List<Walk>.toOverview(
    period: WalkPeriod,
    today: LocalDate,
    zone: ZoneId,
): PatternsOverviewUiState {
    val walks = inPeriod(period, today, zone)
    val firstDay = period.firstDay(today) ?: walks.minOfOrNull { it.startDate(zone) } ?: today
    return PatternsOverviewUiState(
        stats = walks.stats(),
        previousStats = inPeriodBefore(period, today, zone)?.takeIf { it.isNotEmpty() }?.stats(),
        ratingTrend = walks.ratingTrend(firstDay = firstDay, lastDay = today, zone = zone),
    )
}
