package com.example.walklogger.core.model

import java.time.LocalDate
import java.time.ZoneId
import kotlinx.serialization.Serializable

/** Which walks Patterns looks at: those in [period] that fit the [criteria]. */
@Serializable
data class WalkFilter(
    val period: WalkPeriod = WalkPeriod.LAST_30_DAYS,
    /** In the order they were chosen. */
    val criteria: Set<WalkCriterion> = emptySet(),
) {
    fun toggle(criterion: WalkCriterion) = copy(
        criteria = if (criterion in criteria) criteria - criterion else criteria + criterion,
    )

    fun withoutCriteria() = copy(criteria = emptySet())
}

/** A walk has to match one criterion of every type there is in [criteria]. */
fun List<Walk>.matching(criteria: Set<WalkCriterion>, zone: ZoneId): List<Walk> {
    val alternatives = criteria.groupBy { it::class }.values
    return filter { walk -> alternatives.all { type -> type.any { it.matches(walk, zone) } } }
}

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
