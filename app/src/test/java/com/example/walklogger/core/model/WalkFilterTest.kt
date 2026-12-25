package com.example.walklogger.core.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WalkFilterTest {

    private val zone = ZoneOffset.ofHours(2)
    private val today = LocalDate.of(2026, 9, 12)

    private fun walkDaysAgo(days: Long, time: LocalTime = LocalTime.NOON) = Walk(
        id = days,
        dogId = 1,
        handlers = listOf("Anna"),
        startTime = today.minusDays(days).atTime(time).toInstant(zone).toEpochMilli(),
        endTime = null,
    )

    @Test
    fun `a period counts today as its last day`() {
        val walks = (0L..8L).map { walkDaysAgo(it) }
        assertEquals(
            (0L..6L).toList(),
            walks.inPeriod(WalkPeriod.LAST_7_DAYS, today, zone).map { it.id },
        )
    }

    @Test
    fun `the period before is as long and shares no day with the period`() {
        val walks = (0L..20L).map { walkDaysAgo(it) }
        assertEquals(
            (7L..13L).toList(),
            walks.inPeriodBefore(WalkPeriod.LAST_7_DAYS, today, zone)?.map { it.id },
        )
    }

    @Test
    fun `a walk just after midnight belongs to the local day`() {
        val firstDay = listOf(walkDaysAgo(6, LocalTime.of(0, 30)))
        assertEquals(firstDay, firstDay.inPeriod(WalkPeriod.LAST_7_DAYS, today, zone))
        assertEquals(
            emptyList<Walk>(),
            firstDay.inPeriod(WalkPeriod.LAST_7_DAYS, today, ZoneOffset.UTC),
        )
    }

    @Test
    fun `all time keeps every walk and has no period before`() {
        val walks = listOf(walkDaysAgo(0), walkDaysAgo(2_000))
        assertEquals(walks, walks.inPeriod(WalkPeriod.ALL, today, zone))
        assertNull(walks.inPeriodBefore(WalkPeriod.ALL, today, zone))
    }

    @Test
    fun `clearing the criteria keeps the period`() {
        val harness = WalkCriterion.WithEquipment(Equipment.HARNESS)
        val filter = WalkFilter(WalkPeriod.LAST_90_DAYS).toggle(harness)
            .toggle(WalkCriterion.Rated(1))
        assertEquals(setOf(WalkCriterion.Rated(1)), filter.toggle(harness).criteria)
        assertEquals(WalkFilter(WalkPeriod.LAST_90_DAYS), filter.withoutCriteria())
    }
}
