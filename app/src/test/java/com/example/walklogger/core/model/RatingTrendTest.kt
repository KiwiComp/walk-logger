package com.example.walklogger.core.model

import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class RatingTrendTest {

    private val zone = ZoneOffset.ofHours(2)
    private val lastDay = LocalDate.of(2026, 9, 14)
    private val firstDay = lastDay.minusDays(13)

    private fun walkDaysAgo(days: Long, rating: Int?) = Walk(
        id = days,
        dogId = 1,
        handlers = listOf("Anna"),
        startTime = lastDay.minusDays(days).atTime(12, 0).toInstant(zone).toEpochMilli(),
        endTime = null,
        rating = rating,
    )

    @Test
    fun `the weeks are counted back from the last day, oldest first`() {
        val trend = listOf(
            walkDaysAgo(0, rating = 6),
            walkDaysAgo(6, rating = 4),
            walkDaysAgo(7, rating = 1),
            walkDaysAgo(13, rating = 2),
        ).ratingTrend(firstDay, lastDay, zone)

        assertEquals(listOf(1.5f, 5f), trend.weeklyAverages.map { it.rating })
        assertEquals(listOf(2f, 1f, 4f, 6f), trend.walks.map { it.rating })
    }

    @Test
    fun `a dot is placed by when its walk started`() {
        val trend = listOf(walkDaysAgo(0, rating = 5), walkDaysAgo(13, rating = 5))
            .ratingTrend(firstDay, lastDay, zone)

        assertEquals(0.5f / 14, trend.walks.first().position, 0.0001f)
        assertEquals(13.5f / 14, trend.walks.last().position, 0.0001f)
    }

    @Test
    fun `an unrated walk is left out, and so is a week without ratings`() {
        val trend = listOf(walkDaysAgo(0, rating = null), walkDaysAgo(8, rating = 3))
            .ratingTrend(firstDay, lastDay, zone)

        assertEquals(listOf(3f), trend.walks.map { it.rating })
        assertEquals(listOf(3f), trend.weeklyAverages.map { it.rating })
    }
}
