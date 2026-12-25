package com.example.walklogger.core.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import org.junit.Assert.assertEquals
import org.junit.Test

class RatingGroupsTest {

    private val zone = ZoneOffset.ofHours(2)

    private fun walk(
        rating: Int?,
        equipment: Equipment? = null,
        condition: WeatherCondition? = null,
        time: LocalTime = LocalTime.NOON,
        length: Duration = 45.minutes,
    ): Walk {
        val start = LocalDate.of(2026, 9, 12).atTime(time).toInstant(zone).toEpochMilli()
        return Walk(
            id = 1,
            dogId = 1,
            handlers = listOf("Anna"),
            startTime = start,
            endTime = start + length.inWholeMilliseconds,
            rating = rating,
            equipment = equipment,
            weather = condition?.let { WalkWeather(it) },
        )
    }

    @Test
    fun `each group averages its own rated walks`() {
        val walks = listOf(7, 6, 6, null).map { walk(it, Equipment.HARNESS) } +
            listOf(2, 3, 4).map { walk(it, Equipment.COLLAR) } +
            walk(rating = 1, equipment = null)
        assertEquals(
            listOf(
                RatingGroup(Equipment.COLLAR, walkCount = 3, averageRating = 3.0),
                RatingGroup(Equipment.HARNESS, walkCount = 3, averageRating = 19 / 3.0),
            ),
            walks.ratingGroups(zone).equipment,
        )
    }

    @Test
    fun `a group with fewer than three rated walks is left out`() {
        val walks = List(3) { walk(5, condition = WeatherCondition.CLEAR) } +
            List(3) { walk(4, condition = WeatherCondition.RAIN) } +
            List(2) { walk(1, condition = WeatherCondition.SNOW) } +
            walk(rating = null, condition = WeatherCondition.SNOW)
        assertEquals(
            listOf(Precipitation.DRY, Precipitation.RAIN),
            walks.ratingGroups(zone).precipitation.map { it.value },
        )
    }

    @Test
    fun `a single group has nothing to be compared with`() {
        val walks = List(5) { walk(5, Equipment.HARNESS) } + List(2) { walk(5, Equipment.COLLAR) }
        assertEquals(emptyList<RatingGroup<Equipment>>(), walks.ratingGroups(zone).equipment)
    }

    @Test
    fun `time of day follows the local clock`() {
        val walks = List(3) { walk(5, time = LocalTime.of(5, 30)) } +
            List(3) { walk(5, time = LocalTime.of(22, 30)) }
        assertEquals(
            listOf(TimeOfDay.MORNING, TimeOfDay.NIGHT),
            walks.ratingGroups(zone).timeOfDay.map { it.value },
        )
    }

    @Test
    fun `thirty minutes and one hour belong to the middle length`() {
        val expected = mapOf(
            30.minutes - 1.seconds to WalkLength.UNDER_30_MINUTES,
            30.minutes to WalkLength.UP_TO_AN_HOUR,
            60.minutes to WalkLength.UP_TO_AN_HOUR,
            60.minutes + 1.seconds to WalkLength.OVER_AN_HOUR,
        )
        assertEquals(expected, expected.mapValues { (length, _) -> WalkLength.of(length) })
    }
}
