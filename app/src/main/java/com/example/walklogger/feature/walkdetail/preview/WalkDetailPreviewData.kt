package com.example.walklogger.feature.walkdetail.preview

import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.Coordinates
import com.example.walklogger.core.model.Equipment
import com.example.walklogger.core.model.MedicalConcern
import com.example.walklogger.core.model.OptionalRating
import com.example.walklogger.core.model.Stool
import com.example.walklogger.core.model.StoolAnswer
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolQuantity
import com.example.walklogger.core.model.StoolTexture
import com.example.walklogger.core.model.WalkWeather
import com.example.walklogger.core.model.WeatherCondition
import com.example.walklogger.feature.walkdetail.WalkDetailUiState
import java.time.LocalDate
import java.time.LocalTime

/** Fixed content for `@Preview`s only; never reaches the running app. */
internal object WalkDetailPreviewData {
    val complete = WalkDetailUiState(
        isLoading = false,
        date = LocalDate.of(2026, 9, 15),
        startTime = LocalTime.of(7, 12),
        endTime = LocalTime.of(7, 46),
        route = listOf(
            Coordinates(59.3293, 18.0686),
            Coordinates(59.3310, 18.0712),
            Coordinates(59.3328, 18.0695),
        ),
        distanceMeters = 420.0,
        dogName = "Sixten",
        handlers = listOf("Kim"),
        equipment = Equipment.COLLAR,
        rating = 5,
        stool = StoolAnswer(
            stools = listOf(
                Stool(
                    quantity = StoolQuantity.LARGE,
                    textures = listOf(StoolTexture.SOFT),
                    colours = listOf(StoolColour.YELLOWY_BROWN),
                ),
            ),
        ),
        optionalRatings = mapOf(
            OptionalRating.REACTIVITY to 6,
            OptionalRating.ENERGY_LEVEL to 5,
            OptionalRating.RESPONSIVENESS to 3,
            OptionalRating.ENGAGEMENT to 4,
            OptionalRating.DISTRACTION to 6,
        ),
        weather = WalkWeather(
            condition = WeatherCondition.LIGHT_RAIN,
            temperatureCelsius = 6.5,
            rainMm = 0.4,
            snowfallCm = 0.0,
            windSpeedMs = 8.2,
            windGustsMs = 14.6,
        ),
        behaviourIssues = listOf(
            BehaviourIssue(1, "Pulling", key = "pulling"),
            BehaviourIssue(2, "Barking", key = "barking"),
            BehaviourIssue(7, "Vehicle fright", key = "vehicle_fright"),
        ),
        medicalConcerns = listOf(MedicalConcern(4, "Limping", key = "limping")),
        notes =
            "Wind put him on edge from the start. Barked at a passing van on Kungsgatan and " +
                "pulled hard for the first ten minutes, then settled once we reached the park. " +
                "Slight limp on the left hind leg for " +
                "the last stretch — watch it tomorrow.",
    )

    val minimal = WalkDetailUiState(
        isLoading = false,
        date = LocalDate.of(2026, 9, 14),
        startTime = LocalTime.of(18, 5),
        endTime = LocalTime.of(18, 27),
        dogName = "Sixten",
        handlers = listOf("Kim"),
        equipment = Equipment.HARNESS,
        rating = 3,
        notes = "Quick round the block. Fine.",
    )
}
