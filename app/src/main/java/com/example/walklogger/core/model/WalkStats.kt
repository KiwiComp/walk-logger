package com.example.walklogger.core.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class WalkStats(
    val walkCount: Int,
    val totalDuration: Duration,
    /** Over the rated walks only; null when none is rated. */
    val averageRating: Double?,
) {
    val averageDuration: Duration
        get() = if (walkCount == 0) Duration.ZERO else totalDuration / walkCount
}

/** Only for completed walks, since a walk in progress has no duration yet. */
fun List<Walk>.stats() = WalkStats(
    walkCount = size,
    totalDuration = sumOf { checkNotNull(it.endTime) - it.startTime }.milliseconds,
    averageRating = mapNotNull { it.rating }.averageOrNull(),
)

private fun List<Int>.averageOrNull(): Double? = if (isEmpty()) null else average()
