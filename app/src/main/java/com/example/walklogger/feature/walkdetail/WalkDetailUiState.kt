package com.example.walklogger.feature.walkdetail

import androidx.annotation.StringRes
import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.Coordinates
import com.example.walklogger.core.model.Equipment
import com.example.walklogger.core.model.MedicalConcern
import com.example.walklogger.core.model.OptionalRating
import com.example.walklogger.core.model.StoolAnswer
import com.example.walklogger.core.model.WalkWeather
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

data class WalkDetailUiState(
    /** True until the walk has been read; every other field is empty meanwhile. */
    val isLoading: Boolean = true,
    /** True when the walk no longer exists; the screen closes. */
    val isNotFound: Boolean = false,
    val date: LocalDate? = null,
    val showsYear: Boolean = false,
    val startTime: LocalTime? = null,
    val endTime: LocalTime? = null,
    val dogName: String? = null,
    /** A deleted dog's walks are read-only. */
    val isDogDeleted: Boolean = false,
    val handlers: List<String> = emptyList(),
    val equipment: Equipment? = null,
    val rating: Int? = null,
    val optionalRatings: Map<OptionalRating, Int> = emptyMap(),
    val stool: StoolAnswer? = null,
    val weather: WalkWeather? = null,
    val behaviourIssues: List<BehaviourIssue> = emptyList(),
    val medicalConcerns: List<MedicalConcern> = emptyList(),
    val notes: String = "",
    /** The recorded route within the walk's stored times; empty for a walk without one. */
    val route: List<Coordinates> = emptyList(),
    /** Length of [route]; null without one. */
    val distanceMeters: Double? = null,
    val isDiscarding: Boolean = false,
    val isDiscarded: Boolean = false,
    @param:StringRes val userMessage: Int? = null,
) {
    val durationMinutes: Int? =
        if (startTime != null &&
            endTime != null
        ) {
            Duration.between(startTime, endTime).toMinutes().toInt()
        } else {
            null
        }

    val canEdit: Boolean = !isLoading && !isDogDeleted

    val canDiscard: Boolean = !isLoading && !isDogDeleted && !isDiscarding && !isDiscarded
}
