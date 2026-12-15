package com.example.walklogger.core.model

import java.time.LocalDate
import java.time.ZoneId

/** Which walks Patterns looks at. */
data class WalkFilter(val period: WalkPeriod = WalkPeriod.LAST_30_DAYS)

/** The last [days] days with today included, or every walk when it is null. */
enum class WalkPeriod(val days: Long?) {
    LAST_7_DAYS(7),
    LAST_30_DAYS(30),
    LAST_90_DAYS(90),
    ALL(null),
    ;

    /** Null when the period has no first day. */
    fun firstDay(today: LocalDate): LocalDate? = days?.let { today.minusDays(it - 1) }
}

fun List<Walk>.inPeriod(period: WalkPeriod, today: LocalDate, zone: ZoneId): List<Walk> {
    val firstDay = period.firstDay(today) ?: return this
    return filter { it.startDate(zone) in firstDay..today }
}

/** The walks in the equally long period right before [period]; null for a period without a first day. */
fun List<Walk>.inPeriodBefore(period: WalkPeriod, today: LocalDate, zone: ZoneId): List<Walk>? =
    period.days?.let { inPeriod(period, today.minusDays(it), zone) }
