package com.example.walklogger.core.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WalkStatsTest {

    private fun walk(
        minutes: Int = 30,
        rating: Int? = null,
        optionalRatings: Map<OptionalRating, Int> = emptyMap(),
    ) = Walk(
        id = 1,
        dogId = 1,
        handlers = listOf("Anna"),
        startTime = 0,
        endTime = minutes.minutes.inWholeMilliseconds,
        rating = rating,
        optionalRatings = optionalRatings,
    )

    @Test
    fun `an unrated walk counts towards the time but not the average rating`() {
        val stats = listOf(
            walk(20, rating = 6),
            walk(30, rating = null),
            walk(40, rating = 3),
        ).stats()
        assertEquals(3, stats.walkCount)
        assertEquals(90.minutes, stats.totalDuration)
        assertEquals(30.minutes, stats.averageDuration)
        assertEquals(4.5, stats.averageRating)
    }

    @Test
    fun `no walks give no average`() {
        val stats = emptyList<Walk>().stats()
        assertEquals(Duration.ZERO, stats.averageDuration)
        assertNull(stats.averageRating)
    }

    @Test
    fun `an aspect is averaged over the walks it was rated on, and the lowest rating counts`() {
        val stats = listOf(
            walk(optionalRatings = mapOf(OptionalRating.REACTIVITY to 1)),
            walk(
                optionalRatings = mapOf(
                    OptionalRating.REACTIVITY to 4,
                    OptionalRating.ENGAGEMENT to 6,
                ),
            ),
            walk(),
        ).stats()
        assertEquals(
            mapOf(
                OptionalRating.REACTIVITY to AspectRating(average = 2.5, walkCount = 2),
                OptionalRating.ENGAGEMENT to AspectRating(average = 6.0, walkCount = 1),
            ),
            stats.optionalRatings,
        )
    }
}
