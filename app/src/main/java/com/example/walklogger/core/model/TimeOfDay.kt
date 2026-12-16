package com.example.walklogger.core.model

import java.time.LocalTime

/** Each part lasts from [from] up to [until], when the next one starts; night runs past midnight. */
enum class TimeOfDay(val from: LocalTime) {
    MORNING(LocalTime.of(5, 0)),
    DAY(LocalTime.of(10, 0)),
    EVENING(LocalTime.of(17, 0)),
    NIGHT(LocalTime.of(22, 0)),
    ;

    val until: LocalTime get() = entries[(ordinal + 1) % entries.size].from

    companion object {
        fun of(time: LocalTime): TimeOfDay = entries.lastOrNull { time >= it.from } ?: NIGHT
    }
}
