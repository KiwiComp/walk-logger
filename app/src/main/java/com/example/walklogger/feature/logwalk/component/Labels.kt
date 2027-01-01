package com.example.walklogger.feature.logwalk.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.walklogger.R
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolQuantity
import com.example.walklogger.core.model.StoolSpecialCase
import com.example.walklogger.core.model.TemperatureBand
import com.example.walklogger.core.model.WeatherCondition
import com.example.walklogger.feature.logwalk.SaveBlocker

internal val WeatherCondition.labelRes: Int
    @StringRes get() = when (this) {
        WeatherCondition.CLEAR -> R.string.weather_condition_clear
        WeatherCondition.PARTLY_CLOUDY -> R.string.weather_condition_partly_cloudy
        WeatherCondition.CLOUDY -> R.string.weather_condition_cloudy
        WeatherCondition.FOG -> R.string.weather_condition_fog
        WeatherCondition.LIGHT_RAIN -> R.string.weather_condition_light_rain
        WeatherCondition.RAIN -> R.string.weather_condition_rain
        WeatherCondition.HEAVY_RAIN -> R.string.weather_condition_heavy_rain
        WeatherCondition.FREEZING_RAIN -> R.string.weather_condition_freezing_rain
        WeatherCondition.LIGHT_SNOW -> R.string.weather_condition_light_snow
        WeatherCondition.SNOW -> R.string.weather_condition_snow
        WeatherCondition.HEAVY_SNOW -> R.string.weather_condition_heavy_snow
        WeatherCondition.THUNDERSTORM -> R.string.weather_condition_thunderstorm
    }

/** Clear and partly cloudy skies have a night variant; the rest look the same day and night. */
@DrawableRes
internal fun WeatherCondition.iconRes(isDay: Boolean): Int = when (this) {
    WeatherCondition.CLEAR ->
        if (isDay) R.drawable.ic_weather_sunny else R.drawable.ic_weather_clear_night

    WeatherCondition.PARTLY_CLOUDY ->
        if (isDay) {
            R.drawable.ic_weather_partly_cloudy_day
        } else {
            R.drawable.ic_weather_partly_cloudy_night
        }

    WeatherCondition.CLOUDY -> R.drawable.ic_weather_cloud

    WeatherCondition.FOG -> R.drawable.ic_weather_foggy

    WeatherCondition.LIGHT_RAIN -> R.drawable.ic_weather_rainy_light

    WeatherCondition.RAIN -> R.drawable.ic_weather_rainy

    WeatherCondition.HEAVY_RAIN -> R.drawable.ic_weather_rainy_heavy

    WeatherCondition.FREEZING_RAIN -> R.drawable.ic_weather_weather_mix

    WeatherCondition.LIGHT_SNOW -> R.drawable.ic_weather_weather_snowy

    WeatherCondition.SNOW -> R.drawable.ic_weather_snowing

    WeatherCondition.HEAVY_SNOW -> R.drawable.ic_weather_snowing_heavy

    WeatherCondition.THUNDERSTORM -> R.drawable.ic_weather_thunderstorm
}

internal val TemperatureBand.labelRes: Int
    @StringRes get() = when (this) {
        TemperatureBand.EXTREMELY_COLD -> R.string.temperature_band_extremely_cold
        TemperatureBand.VERY_COLD -> R.string.temperature_band_very_cold
        TemperatureBand.COLD -> R.string.temperature_band_cold
        TemperatureBand.COOL -> R.string.temperature_band_cool
        TemperatureBand.MILD -> R.string.temperature_band_mild
        TemperatureBand.WARM -> R.string.temperature_band_warm
        TemperatureBand.VERY_WARM -> R.string.temperature_band_very_warm
    }

internal val StoolQuantity.labelRes: Int
    @StringRes get() = when (this) {
        StoolQuantity.SMALL -> R.string.stool_quantity_small
        StoolQuantity.SMALL_NORMAL -> R.string.stool_quantity_small_normal
        StoolQuantity.NORMAL -> R.string.stool_quantity_normal
        StoolQuantity.NORMAL_LARGE -> R.string.stool_quantity_normal_large
        StoolQuantity.LARGE -> R.string.stool_quantity_large
    }

/** Null for the stops without a name; the slider shows only a tick for those. */
internal val StoolQuantity.sliderLabelRes: Int?
    @StringRes get() = when (this) {
        StoolQuantity.SMALL_NORMAL, StoolQuantity.NORMAL_LARGE -> null
        else -> labelRes
    }

internal val StoolQuantity.sliderDescriptionRes: Int?
    @StringRes get() = when (this) {
        StoolQuantity.SMALL_NORMAL -> R.string.stool_quantity_between_small_normal
        StoolQuantity.NORMAL_LARGE -> R.string.stool_quantity_between_normal_large
        else -> null
    }

internal val StoolColour.labelRes: Int
    @StringRes get() = when (this) {
        StoolColour.LIGHT_BROWN -> R.string.stool_colour_light_brown
        StoolColour.MEDIUM_BROWN -> R.string.stool_colour_medium_brown
        StoolColour.DARK_BROWN -> R.string.stool_colour_dark_brown
        StoolColour.BLACK -> R.string.stool_colour_black
        StoolColour.YELLOWY_BROWN -> R.string.stool_colour_yellowy_brown
        StoolColour.BRIGHT_YELLOW -> R.string.stool_colour_bright_yellow
        StoolColour.GREY -> R.string.stool_colour_grey
        StoolColour.GREEN -> R.string.stool_colour_green
    }

internal val StoolSpecialCase.labelRes: Int
    @StringRes get() = when (this) {
        StoolSpecialCase.BLOOD -> R.string.stool_special_blood
        StoolSpecialCase.WHITE_SPECKS -> R.string.stool_special_white_specks
        StoolSpecialCase.MUCUS -> R.string.stool_special_mucus
    }

internal val SaveBlocker.messageRes: Int
    @StringRes get() = when (this) {
        SaveBlocker.HANDLER -> R.string.log_past_walk_needs_handler
        SaveBlocker.TIMES -> R.string.log_past_walk_needs_times
        SaveBlocker.END_BEFORE_START -> R.string.log_past_walk_needs_end_after_start
        SaveBlocker.IN_FUTURE -> R.string.log_past_walk_needs_past_end
        SaveBlocker.RATING -> R.string.log_past_walk_needs_rating
    }
