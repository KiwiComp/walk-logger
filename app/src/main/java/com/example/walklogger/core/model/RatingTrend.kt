package com.example.walklogger.core.model

import com.example.walklogger.core.common.toEpochMilli
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

private const val DAYS_PER_WEEK = 7

/** The ratings from [firstDay] to [lastDay], each placed by when its walk started. */
data class RatingTrend(
    val firstDay: LocalDate,
    val lastDay: LocalDate,
    val walks: List<RatingPoint>,
    /** Oldest first, one per week with a rated walk. */
    val weeklyAverages: List<RatingPoint>,
)

/** [position] runs from 0 at the start of the first day to 1 at the end of the last. */
data class RatingPoint(val position: Float, val rating: Float)

/**
 * The weeks are counted back from [lastDay], so the newest one is always whole. An average sits at the
 * mean position of its walks, which keeps the line among the dots it sums up.
 */
fun List<Walk>.ratingTrend(firstDay: LocalDate, lastDay: LocalDate, zone: ZoneId): RatingTrend {
    val start = firstDay.atStartOfDay().toEpochMilli(zone)
    val end = lastDay.plusDays(1).atStartOfDay().toEpochMilli(zone)
    val pointsByWeek = filter { it.rating != null }
        .sortedBy { it.startTime }
        .groupBy(
            keySelector = { ChronoUnit.DAYS.between(it.startDate(zone), lastDay) / DAYS_PER_WEEK },
            valueTransform = {
                RatingPoint(
                    position = (it.startTime - start).toFloat() / (end - start),
                    rating = checkNotNull(it.rating).toFloat(),
                )
            },
        )
    return RatingTrend(
        firstDay = firstDay,
        lastDay = lastDay,
        walks = pointsByWeek.values.flatten(),
        weeklyAverages = pointsByWeek.values.map { week ->
            RatingPoint(
                position = week.map { it.position }.average().toFloat(),
                rating = week.map { it.rating }.average().toFloat(),
            )
        },
    )
}
