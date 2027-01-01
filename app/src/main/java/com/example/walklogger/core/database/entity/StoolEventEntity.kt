package com.example.walklogger.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolQuantity
import com.example.walklogger.core.model.StoolSpecialCase
import com.example.walklogger.core.model.StoolTexture

/** One row per stool passed on a walk; rows go with the walk. */
@Entity(
    tableName = "stool_events",
    indices = [Index("walkId")],
    foreignKeys = [
        ForeignKey(
            entity = WalkEntity::class,
            parentColumns = ["id"],
            childColumns = ["walkId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class StoolEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val walkId: Long,
    val quantity: StoolQuantity? = null,
    val textures: List<StoolTexture>? = null,
    val colours: List<StoolColour>? = null,
    val specialCases: List<StoolSpecialCase>? = null,
)
