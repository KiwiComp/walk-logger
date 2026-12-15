package com.example.walklogger.core.ui.component

import com.example.walklogger.core.model.Equipment
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.startLocalTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** One completed walk as the day timelines on Log, Calendar and Patterns show it. */
data class TimelineWalk(
    val id: Long,
    val startTime: LocalTime,
    val duration: Duration,
    /** Null for a walk without a recorded route. */
    val distanceMeters: Double?,
    val equipment: Equipment?,
    val rating: Int?,
    val note: String,
    val hasPassedStool: Boolean?,
)

/** Only for a completed walk, since the timeline shows its duration. */
fun Walk.toTimelineWalk(zone: ZoneId, distanceMeters: Double? = null) = TimelineWalk(
    id = id,
    startTime = startLocalTime(zone),
    duration = (checkNotNull(endTime) { "walk $id has not finished" } - startTime).milliseconds,
    distanceMeters = distanceMeters,
    equipment = equipment,
    rating = rating,
    note = notes,
    hasPassedStool = stool?.passed,
)
