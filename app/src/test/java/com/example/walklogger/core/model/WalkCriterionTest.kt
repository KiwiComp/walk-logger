package com.example.walklogger.core.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class WalkCriterionTest {

    private val zone = ZoneOffset.ofHours(2)

    private fun walk(
        id: Long,
        time: LocalTime = LocalTime.NOON,
        rating: Int? = null,
        equipment: Equipment? = null,
        weather: WalkWeather? = null,
        stool: StoolAnswer? = null,
    ) = Walk(
        id = id,
        dogId = 1,
        handlers = listOf("Anna"),
        startTime = LocalDate.of(2026, 9, 12).atTime(time).toInstant(zone).toEpochMilli(),
        endTime = null,
        rating = rating,
        equipment = equipment,
        weather = weather,
        stool = stool,
    )

    private fun List<Walk>.idsMatching(vararg criteria: WalkCriterion) =
        matching(criteria.toSet(), zone).map { it.id }

    @Test
    fun `a part of the day starts on its hour and night runs past midnight`() {
        val expected = mapOf(
            LocalTime.of(4, 59) to TimeOfDay.NIGHT,
            LocalTime.of(5, 0) to TimeOfDay.MORNING,
            LocalTime.of(9, 59) to TimeOfDay.MORNING,
            LocalTime.of(10, 0) to TimeOfDay.DAY,
            LocalTime.of(16, 59) to TimeOfDay.DAY,
            LocalTime.of(17, 0) to TimeOfDay.EVENING,
            LocalTime.of(21, 59) to TimeOfDay.EVENING,
            LocalTime.of(22, 0) to TimeOfDay.NIGHT,
            LocalTime.MIDNIGHT to TimeOfDay.NIGHT,
        )
        assertEquals(expected, expected.mapValues { (time, _) -> TimeOfDay.of(time) })
    }

    @Test
    fun `time of day follows the local clock`() {
        val walks = listOf(walk(id = 1, time = LocalTime.of(5, 30)))
        assertEquals(listOf(1L), walks.idsMatching(WalkCriterion.StartedIn(TimeOfDay.MORNING)))
    }

    @Test
    fun `zero and ten degrees belong to the middle range`() {
        val expected = mapOf(
            -0.1 to TemperatureRange.BELOW_ZERO,
            0.0 to TemperatureRange.ZERO_TO_TEN,
            10.0 to TemperatureRange.ZERO_TO_TEN,
            10.1 to TemperatureRange.ABOVE_TEN,
        )
        assertEquals(expected, expected.mapValues { (celsius, _) -> TemperatureRange.of(celsius) })
    }

    @Test
    fun `criteria of one type are alternatives and different types all have to match`() {
        val walks = listOf(
            walk(id = 1, rating = 1, equipment = Equipment.HARNESS),
            walk(id = 2, rating = 2, equipment = Equipment.HARNESS),
            walk(id = 3, rating = 2, equipment = Equipment.COLLAR),
            walk(id = 4, rating = 3, equipment = Equipment.HARNESS),
        )
        assertEquals(
            listOf(1L, 2L),
            walks.idsMatching(
                WalkCriterion.Rated(1),
                WalkCriterion.Rated(2),
                WalkCriterion.WithEquipment(Equipment.HARNESS),
            ),
        )
    }

    @Test
    fun `precipitation and temperature both have to match`() {
        val walks = listOf(
            walk(id = 1, weather = WalkWeather(WeatherCondition.CLEAR, temperatureCelsius = -5.0)),
            walk(id = 2, weather = WalkWeather(WeatherCondition.CLEAR, temperatureCelsius = 5.0)),
            walk(id = 3, weather = WalkWeather(WeatherCondition.SNOW, temperatureCelsius = -5.0)),
        )
        assertEquals(
            listOf(1L),
            walks.idsMatching(
                WalkCriterion.WithPrecipitation(Precipitation.DRY),
                WalkCriterion.WithTemperature(TemperatureRange.BELOW_ZERO),
            ),
        )
    }

    @Test
    fun `one unusual colour or special case among the stools is enough`() {
        val brown = Stool(colours = listOf(StoolColour.MEDIUM_BROWN))
        val walks = listOf(
            walk(id = 1, stool = StoolAnswer(listOf(brown))),
            walk(
                id = 2,
                stool = StoolAnswer(listOf(brown, Stool(colours = listOf(StoolColour.BLACK)))),
            ),
            walk(
                id = 3,
                stool = StoolAnswer(
                    listOf(brown.copy(specialCases = listOf(StoolSpecialCase.MUCUS))),
                ),
            ),
        )
        assertEquals(listOf(2L, 3L), walks.idsMatching(WalkCriterion.UnusualStoolColour))
    }

    @Test
    fun `a walk without the logged detail never matches`() {
        val walks = listOf(walk(id = 1), walk(id = 2, stool = StoolAnswer(listOf(Stool()))))
        listOf(
            WalkCriterion.Rated(4),
            WalkCriterion.WithEquipment(Equipment.COLLAR),
            WalkCriterion.WithPrecipitation(Precipitation.DRY),
            WalkCriterion.WithTemperature(TemperatureRange.ZERO_TO_TEN),
            WalkCriterion.UnusualStoolColour,
        ).forEach { assertEquals("$it", emptyList<Long>(), walks.idsMatching(it)) }
    }
}
