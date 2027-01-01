package com.example.walklogger.core.model

import java.time.ZoneId
import kotlinx.serialization.Serializable

/** One thing a walk can be filtered on. Criteria of the same type are alternatives to each other. */
@Serializable
sealed interface WalkCriterion {

    fun matches(walk: Walk, zone: ZoneId): Boolean

    @Serializable
    data class Rated(val rating: Int) : WalkCriterion {
        override fun matches(walk: Walk, zone: ZoneId) = walk.rating == rating
    }

    @Serializable
    data class WithEquipment(val equipment: Equipment) : WalkCriterion {
        override fun matches(walk: Walk, zone: ZoneId) = walk.equipment == equipment
    }

    @Serializable
    data class StartedIn(val timeOfDay: TimeOfDay) : WalkCriterion {
        override fun matches(walk: Walk, zone: ZoneId) =
            TimeOfDay.of(walk.startLocalTime(zone)) == timeOfDay
    }

    @Serializable
    data class WalkedBy(val handler: String) : WalkCriterion {
        override fun matches(walk: Walk, zone: ZoneId) = handler in walk.handlers
    }

    @Serializable
    data class WithPrecipitation(val precipitation: Precipitation) : WalkCriterion {
        override fun matches(walk: Walk, zone: ZoneId) =
            walk.weather?.condition?.precipitation == precipitation
    }

    @Serializable
    data class WithTemperature(val range: TemperatureRange) : WalkCriterion {
        override fun matches(walk: Walk, zone: ZoneId) =
            walk.weather?.temperatureCelsius?.let(TemperatureRange::of) == range
    }

    @Serializable
    data class WithBehaviour(val issue: BehaviourIssue) : WalkCriterion {
        override fun matches(walk: Walk, zone: ZoneId) =
            walk.behaviourIssues.any { it.id == issue.id }
    }

    @Serializable
    data class WithConcern(val concern: MedicalConcern) : WalkCriterion {
        override fun matches(walk: Walk, zone: ZoneId) =
            walk.medicalConcerns.any { it.id == concern.id }
    }

    @Serializable
    data object UnusualStoolColour : WalkCriterion {
        override fun matches(walk: Walk, zone: ZoneId) = walk.stool?.stools.orEmpty().any { stool ->
            stool.colours.any { !it.isTypical } || stool.specialCases.isNotEmpty()
        }
    }
}

enum class Precipitation { DRY, RAIN, SNOW }

val WeatherCondition.precipitation: Precipitation
    get() = when (this) {
        WeatherCondition.CLEAR,
        WeatherCondition.PARTLY_CLOUDY,
        WeatherCondition.CLOUDY,
        WeatherCondition.FOG,
        -> Precipitation.DRY

        WeatherCondition.LIGHT_RAIN,
        WeatherCondition.RAIN,
        WeatherCondition.HEAVY_RAIN,
        WeatherCondition.FREEZING_RAIN,
        WeatherCondition.THUNDERSTORM,
        -> Precipitation.RAIN

        WeatherCondition.LIGHT_SNOW,
        WeatherCondition.SNOW,
        WeatherCondition.HEAVY_SNOW,
        -> Precipitation.SNOW
    }

/** Both 0 °C and 10 °C belong to the middle range. */
enum class TemperatureRange {
    BELOW_ZERO,
    ZERO_TO_TEN,
    ABOVE_TEN,
    ;

    companion object {
        fun of(celsius: Double): TemperatureRange = when {
            celsius < 0 -> BELOW_ZERO
            celsius <= 10 -> ZERO_TO_TEN
            else -> ABOVE_TEN
        }
    }
}
