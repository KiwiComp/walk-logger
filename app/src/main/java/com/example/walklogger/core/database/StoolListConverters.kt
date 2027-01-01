package com.example.walklogger.core.database

import androidx.room.TypeConverter
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolSpecialCase
import com.example.walklogger.core.model.StoolTexture

/** Stores each stool list as comma-separated enum names in a single TEXT column; an empty list is "". */
class StoolListConverters {
    @TypeConverter
    fun textureListToString(value: List<StoolTexture>?): String? = value?.encode()

    @TypeConverter
    fun stringToTextureList(value: String?): List<StoolTexture>? = value?.decode()

    @TypeConverter
    fun colourListToString(value: List<StoolColour>?): String? = value?.encode()

    @TypeConverter
    fun stringToColourList(value: String?): List<StoolColour>? = value?.decode()

    @TypeConverter
    fun specialCaseListToString(value: List<StoolSpecialCase>?): String? = value?.encode()

    @TypeConverter
    fun stringToSpecialCaseList(value: String?): List<StoolSpecialCase>? = value?.decode()
}

private fun <E : Enum<E>> List<E>.encode(): String = joinToString(",") { it.name }

private inline fun <reified E : Enum<E>> String.decode(): List<E> =
    split(",").filter { it.isNotEmpty() }.map { enumValueOf<E>(it) }
