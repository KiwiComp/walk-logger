package com.example.walklogger.core.model

/**
 * A logged walk. Domain model, independent of how it is stored or displayed.
 * Times are epoch millis. Rating and conditions are null until the walk has been logged.
 */
data class Walk(
    val id: Long,
    val dogId: Long,
    /** Who walked the dog; at least one name. */
    val handlers: List<String>,
    val startTime: Long,
    val endTime: Long?,
    val notes: String = "",
    val equipment: Equipment? = null,
    val rating: Int? = null,
    val weather: WalkWeather? = null,
    val behaviourIssues: List<BehaviourIssue> = emptyList(),
    val medicalConcerns: List<MedicalConcern> = emptyList(),
    /** Only the aspects the handler chose to rate; each on [RATING_RANGE], 1 least, 7 most. */
    val optionalRatings: Map<OptionalRating, Int> = emptyMap(),
    /** Null until the handler has actively answered whether the dog passed stool. */
    val stool: StoolAnswer? = null,
) {
    init {
        require(handlers.isNotEmpty()) { "a walk needs at least one handler" }
        require(rating == null || rating in RATING_RANGE) {
            "rating must be in $RATING_RANGE, was $rating"
        }
        optionalRatings.forEach { (aspect, value) ->
            require(value in RATING_RANGE) { "$aspect rating must be in $RATING_RANGE, was $value" }
        }
    }

    val isActive: Boolean get() = endTime == null

    companion object {
        val RATING_RANGE = 1..7
    }
}

enum class Equipment { COLLAR, HARNESS }

/** The aspects of a walk that can be rated on top of the overall rating. */
enum class OptionalRating { REACTIVITY, ENERGY_LEVEL, RESPONSIVENESS, ENGAGEMENT, DISTRACTION }

/** The handler's answer to whether the dog passed stool: every [stools] of the walk, none for No. */
data class StoolAnswer(val stools: List<Stool>) {
    val passed: Boolean get() = stools.isNotEmpty()
}

/** One stool. Texture, colour and special case can each hold any number of values. */
data class Stool(
    val quantity: StoolQuantity? = null,
    val textures: List<StoolTexture> = emptyList(),
    val colours: List<StoolColour> = emptyList(),
    val specialCases: List<StoolSpecialCase> = emptyList(),
)

/** [SMALL_NORMAL] and [NORMAL_LARGE] are unnamed stops between the named ones on the slider. */
enum class StoolQuantity { SMALL, SMALL_NORMAL, NORMAL, NORMAL_LARGE, LARGE }

enum class StoolTexture { HARD, FIRM, SOFT, MUSHY, LIQUID }

/** [isTypical] marks the shades of a healthy stool; every other colour is worth a closer look. */
enum class StoolColour(val isTypical: Boolean) {
    LIGHT_BROWN(isTypical = true),
    MEDIUM_BROWN(isTypical = true),
    DARK_BROWN(isTypical = true),
    BLACK(isTypical = false),
    YELLOWY_BROWN(isTypical = false),
    BRIGHT_YELLOW(isTypical = false),
    GREY(isTypical = false),
    GREEN(isTypical = false),
}

/** Signs that can show up in any colour, so they are kept apart from [StoolColour]. */
enum class StoolSpecialCase { BLOOD, WHITE_SPECKS, MUCUS }
