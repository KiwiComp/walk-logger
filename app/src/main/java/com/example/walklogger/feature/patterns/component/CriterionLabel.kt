package com.example.walklogger.feature.patterns.component

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.walklogger.R
import com.example.walklogger.core.model.Precipitation
import com.example.walklogger.core.model.TemperatureRange
import com.example.walklogger.core.model.TimeOfDay
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.ui.component.label
import com.example.walklogger.core.ui.component.labelRes

@Composable
internal fun WalkCriterion.label(): String = when (this) {
    is WalkCriterion.Rated -> stringResource(R.string.rating_face_description, rating)
    is WalkCriterion.WithEquipment -> stringResource(equipment.labelRes)
    is WalkCriterion.StartedIn -> stringResource(timeOfDay.labelRes)
    is WalkCriterion.WalkedBy -> handler
    is WalkCriterion.WithPrecipitation -> stringResource(precipitation.labelRes)
    is WalkCriterion.WithTemperature -> stringResource(range.labelRes)
    is WalkCriterion.WithBehaviour -> issue.label()
    is WalkCriterion.WithConcern -> concern.label()
    WalkCriterion.UnusualStoolColour -> stringResource(R.string.patterns_filter_unusual_stool)
}

internal val TimeOfDay.labelRes: Int
    @StringRes get() = when (this) {
        TimeOfDay.MORNING -> R.string.time_of_day_morning
        TimeOfDay.DAY -> R.string.time_of_day_day
        TimeOfDay.EVENING -> R.string.time_of_day_evening
        TimeOfDay.NIGHT -> R.string.time_of_day_night
    }

internal val Precipitation.labelRes: Int
    @StringRes get() = when (this) {
        Precipitation.DRY -> R.string.precipitation_dry
        Precipitation.RAIN -> R.string.precipitation_rain
        Precipitation.SNOW -> R.string.precipitation_snow
    }

private val TemperatureRange.labelRes: Int
    @StringRes get() = when (this) {
        TemperatureRange.BELOW_ZERO -> R.string.temperature_range_below_zero
        TemperatureRange.ZERO_TO_TEN -> R.string.temperature_range_zero_to_ten
        TemperatureRange.ABOVE_TEN -> R.string.temperature_range_above_ten
    }
