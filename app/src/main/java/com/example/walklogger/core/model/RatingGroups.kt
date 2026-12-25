package com.example.walklogger.core.model

import java.time.ZoneId
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

/** Below this a single walk could pass for a pattern. */
private const val MIN_WALKS_PER_GROUP = 3

/** How well walks went depending on the circumstances. A list is empty when it has nothing to compare. */
data class RatingGroups(
    val equipment: List<RatingGroup<Equipment>>,
    val timeOfDay: List<RatingGroup<TimeOfDay>>,
    val precipitation: List<RatingGroup<Precipitation>>,
    val length: List<RatingGroup<WalkLength>>,
)

/** The rated walks that have [value] in common. */
data class RatingGroup<out T>(val value: T, val walkCount: Int, val averageRating: Double)

/** Both 30 minutes and 1 hour belong to the middle length. */
enum class WalkLength {
    UNDER_30_MINUTES,
    UP_TO_AN_HOUR,
    OVER_AN_HOUR,
    ;

    companion object {
        fun of(duration: Duration): WalkLength = when {
            duration < 30.minutes -> UNDER_30_MINUTES
            duration <= 60.minutes -> UP_TO_AN_HOUR
            else -> OVER_AN_HOUR
        }
    }
}

/** Only for completed walks, since a walk in progress has no length yet. */
fun List<Walk>.ratingGroups(zone: ZoneId) = RatingGroups(
    equipment = ratedBy { it.equipment },
    timeOfDay = ratedBy { TimeOfDay.of(it.startLocalTime(zone)) },
    precipitation = ratedBy { it.weather?.condition?.precipitation },
    length = ratedBy {
        WalkLength.of((checkNotNull(it.endTime) - it.startTime).milliseconds)
    },
)

private fun <T : Comparable<T>> List<Walk>.ratedBy(valueOf: (Walk) -> T?): List<RatingGroup<T>> {
    val ratings = mutableMapOf<T, MutableList<Int>>()
    forEach { walk ->
        val value = valueOf(walk)
        if (value != null && walk.rating != null) {
            ratings.getOrPut(value) { mutableListOf() } += walk.rating
        }
    }
    return ratings
        .filterValues { it.size >= MIN_WALKS_PER_GROUP }
        .map { (value, ratings) -> RatingGroup(value, ratings.size, ratings.average()) }
        .sortedBy { it.value }
        .takeIf { it.size > 1 }
        .orEmpty()
}
