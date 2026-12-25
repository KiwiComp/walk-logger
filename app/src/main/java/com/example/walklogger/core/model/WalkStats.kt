package com.example.walklogger.core.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class WalkStats(
    val walkCount: Int,
    val totalDuration: Duration,
    /** Over the rated walks only; null when none is rated. */
    val averageRating: Double?,
    /** Each aspect over the walks it was rated on; aspects never rated are left out. */
    val optionalRatings: Map<OptionalRating, AspectRating> = emptyMap(),
) {
    val averageDuration: Duration
        get() = if (walkCount == 0) Duration.ZERO else totalDuration / walkCount
}

/** The [average] of an aspect and how many walks it was rated on. */
data class AspectRating(val average: Double, val walkCount: Int)

/** Only for completed walks, since a walk in progress has no duration yet. */
fun List<Walk>.stats() = WalkStats(
    walkCount = size,
    totalDuration = sumOf { checkNotNull(it.endTime) - it.startTime }.milliseconds,
    averageRating = mapNotNull { it.rating }.averageOrNull(),
    optionalRatings = OptionalRating.entries.associateWith { aspect ->
        mapNotNull { it.optionalRatings[aspect] }
    }
        .filterValues { it.isNotEmpty() }
        .mapValues { (_, ratings) -> AspectRating(ratings.average(), ratings.size) },
)

private fun List<Int>.averageOrNull(): Double? = if (isEmpty()) null else average()
