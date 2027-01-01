package com.example.walklogger.feature.patterns.preview

import com.example.walklogger.core.common.toEpochMilli
import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.Equipment
import com.example.walklogger.core.model.MedicalConcern
import com.example.walklogger.core.model.OptionalRating
import com.example.walklogger.core.model.Precipitation
import com.example.walklogger.core.model.Stool
import com.example.walklogger.core.model.StoolAnswer
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolTexture
import com.example.walklogger.core.model.TimeOfDay
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.model.WalkPeriod
import com.example.walklogger.core.model.WalkWeather
import com.example.walklogger.core.model.WeatherCondition
import com.example.walklogger.core.model.groupByStartDate
import com.example.walklogger.core.model.precipitation
import com.example.walklogger.core.ui.component.toTimelineWalk
import com.example.walklogger.feature.patterns.PatternsFilterOptions
import com.example.walklogger.feature.patterns.PatternsUiState
import com.example.walklogger.feature.patterns.toOverview
import com.example.walklogger.feature.patterns.walks.PatternWalksDayUiState
import com.example.walklogger.feature.patterns.walks.PatternWalksUiState
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

/** Made-up walks with a pattern to find: the dog pulls in the evening and rates worse then and in the rain. */
internal object PatternsPreviewData {
    private const val WALK_COUNT = 160
    private const val RECENT_WALK_COUNT = 40
    private const val MINUTE_MILLIS = 60_000L

    private val pulling = BehaviourIssue(id = 1, name = "Pulling", key = "pulling")
    private val barking = BehaviourIssue(id = 2, name = "Barking", key = "barking")
    private val userAdded = BehaviourIssue(id = 100, name = "Eats gravel all the way home")

    private val lunging = BehaviourIssue(id = 3, name = "Lunging", key = "lunging")
    private val dogReactivity =
        BehaviourIssue(id = 4, name = "Dog reactivity", key = "dog_reactivity")

    private val diarrhoea = MedicalConcern(id = 1, name = "Diarrhoea", key = "diarrhoea")
    private val limping = MedicalConcern(id = 4, name = "Limping", key = "limping")

    private val conditions = listOf(
        WeatherCondition.CLOUDY,
        WeatherCondition.RAIN,
        WeatherCondition.CLEAR,
        WeatherCondition.PARTLY_CLOUDY,
        WeatherCondition.LIGHT_SNOW,
        WeatherCondition.FOG,
        WeatherCondition.LIGHT_RAIN,
    )

    val filterOptions = PatternsFilterOptions(
        handlers = listOf("Anna", "Elin", "Jonas"),
        behaviourIssues = listOf(
            pulling,
            barking,
            lunging,
            dogReactivity,
            BehaviourIssue(id = 5, name = "People reactivity", key = "people_reactivity"),
            BehaviourIssue(id = 6, name = "Noise fright", key = "noise_fright"),
            BehaviourIssue(id = 7, name = "Vehicle fright", key = "vehicle_fright"),
            userAdded,
        ),
        medicalConcerns = listOf(
            diarrhoea,
            MedicalConcern(id = 2, name = "Vomit", key = "vomit"),
            MedicalConcern(id = 3, name = "Scooting", key = "scooting"),
            limping,
        ),
    )

    private val startTimes = listOf(
        LocalTime.of(7, 5),
        LocalTime.of(18, 20),
        LocalTime.of(12, 30),
        LocalTime.of(19, 45),
        LocalTime.of(22, 40),
    )

    private val notes = listOf(
        "Long morning loop, calm the whole way.",
        "",
        "Met two dogs by the river and pulled towards both of them, then settled down on the way home.",
        "Quick errand walk.",
    )

    private val today = LocalDate.of(2026, 9, 12)

    val uiState = PatternsUiState(
        filterOptions = filterOptions,
        overview = walks(today, ZoneOffset.UTC)
            .toOverview(WalkFilter(), today, ZoneOffset.UTC),
        hasWalks = true,
        activeDogName = "Sixten",
    )

    private val filter = WalkFilter()
        .toggle(WalkCriterion.WithEquipment(Equipment.HARNESS))
        .toggle(WalkCriterion.StartedIn(TimeOfDay.MORNING))
        .toggle(WalkCriterion.Rated(6))
        .toggle(WalkCriterion.Rated(7))

    val filteredUiState = uiState.copy(
        filter = filter,
        overview = walks(today, ZoneOffset.UTC).toOverview(filter, today, ZoneOffset.UTC),
    )

    private val noMatchesFilter = filter.toggle(WalkCriterion.WalkedBy("Nobody"))

    val noMatchesUiState = uiState.copy(
        filter = noMatchesFilter,
        overview = walks(today, ZoneOffset.UTC)
            .toOverview(noMatchesFilter, today, ZoneOffset.UTC),
    )

    val emptyPeriodUiState = uiState.copy(
        filter = WalkFilter(WalkPeriod.LAST_7_DAYS),
        overview = emptyList<Walk>().toOverview(
            WalkFilter(WalkPeriod.LAST_7_DAYS),
            today,
            ZoneOffset.UTC,
        ),
    )

    val patternWalksUiState = PatternWalksUiState(
        filter = filter,
        criterion = WalkCriterion.WithBehaviour(pulling),
        days = walks(today, ZoneOffset.UTC).take(5).groupByStartDate(ZoneOffset.UTC)
            .map { (date, walks) ->
                PatternWalksDayUiState(
                    date = date,
                    isToday = date == today,
                    showsYear = false,
                    walks = walks.map { it.toTimelineWalk(ZoneOffset.UTC) },
                )
            }
            .sortedByDescending { it.date },
    )

    val noWalksUiState = emptyPeriodUiState.copy(hasWalks = false)

    val noDogUiState = noWalksUiState.copy(activeDogName = null)

    /** About 40 walks a month over the four months before [today], somewhat fewer in the older months. */
    fun walks(today: LocalDate, zone: ZoneId): List<Walk> = (0 until WALK_COUNT)
        .filter { it < RECENT_WALK_COUNT || it % 7 != 3 }
        .map { index -> walk(index, today.minusDays(1L + index * 3 / 4), zone) }

    private fun walk(index: Int, date: LocalDate, zone: ZoneId): Walk {
        val startTime = startTimes[index % startTimes.size]
        val isEvening = startTime.hour in 17..21
        val condition = conditions[index % conditions.size]
        val start = date.atTime(startTime).toEpochMilli(zone)
        return Walk(
            id = index + 1L,
            dogId = 1,
            handlers = if (index % 8 ==
                0
            ) {
                listOf("Anna", "Elin")
            } else {
                listOf(if (index % 3 == 1) "Jonas" else "Anna")
            },
            startTime = start,
            endTime = start + (20 + index % 7 * 9) * MINUTE_MILLIS,
            notes = notes[index % notes.size],
            equipment = if (index % 3 == 0) Equipment.COLLAR else Equipment.HARNESS,
            rating = when {
                index % 11 == 10 -> null
                isEvening -> 2 + index % 4
                condition.precipitation == Precipitation.RAIN -> 4 + index % 2
                else -> 5 + index % 3
            },
            behaviourIssues = listOfNotNull(
                pulling.takeIf { isEvening && index % 4 != 0 },
                barking.takeIf { index % 6 == 0 },
                lunging.takeIf { index % 10 == 3 },
                dogReactivity.takeIf { index % 7 == 2 },
                userAdded.takeIf { index % 9 == 0 },
            ),
            medicalConcerns = listOfNotNull(
                diarrhoea.takeIf { index % 20 == 11 },
                limping.takeIf { index % 30 == 17 },
            ),
            optionalRatings = mapOf(
                OptionalRating.REACTIVITY to if (isEvening) 5 else 2,
                OptionalRating.ENERGY_LEVEL to 4 + index % 3,
                OptionalRating.RESPONSIVENESS to if (isEvening) 3 else 5,
                OptionalRating.ENGAGEMENT to 3 + index % 4,
                OptionalRating.DISTRACTION to if (isEvening) 5 else 3,
            ).takeIf { index % 4 != 1 }.orEmpty(),
            weather = WalkWeather(
                condition = condition,
                temperatureCelsius = if (condition == WeatherCondition.LIGHT_SNOW) {
                    -3.0
                } else {
                    4.0 + index % 10
                },
            ).takeIf { index % 12 != 5 },
            stool = StoolAnswer(
                stools = listOf(
                    Stool(
                        textures = listOf(
                            when {
                                index % 20 == 11 -> StoolTexture.LIQUID
                                index % 6 == 0 -> StoolTexture.SOFT
                                index % 13 == 7 -> StoolTexture.MUSHY
                                else -> StoolTexture.FIRM
                            },
                        ),
                        colours = listOf(
                            if (index % 20 == 11) StoolColour.GREEN else StoolColour.MEDIUM_BROWN,
                        ),
                    ),
                ),
            ).takeIf { index % 5 != 4 },
        )
    }
}
