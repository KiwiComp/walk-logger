package com.example.walklogger.feature.patterns.preview

import com.example.walklogger.core.common.toEpochMilli
import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.Equipment
import com.example.walklogger.core.model.Stool
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.model.WalkPeriod
import com.example.walklogger.feature.patterns.PatternsUiState
import com.example.walklogger.feature.patterns.toOverview
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

/** Made-up walks with a pattern to find: the dog pulls in the evening and rates worse then. */
internal object PatternsPreviewData {
    private const val WALK_COUNT = 160
    private const val RECENT_WALK_COUNT = 40
    private const val MINUTE_MILLIS = 60_000L

    private val pulling = BehaviourIssue(id = 1, name = "Pulling", key = "pulling")
    private val barking = BehaviourIssue(id = 2, name = "Barking", key = "barking")
    private val userAdded = BehaviourIssue(id = 100, name = "Eats gravel all the way home")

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
        overview = walks(today, ZoneOffset.UTC)
            .toOverview(WalkPeriod.LAST_30_DAYS, today, ZoneOffset.UTC),
        hasWalks = true,
        activeDogName = "Sixten",
    )

    val emptyPeriodUiState = uiState.copy(
        filter = WalkFilter(WalkPeriod.LAST_7_DAYS),
        overview = emptyList<Walk>().toOverview(WalkPeriod.LAST_7_DAYS, today, ZoneOffset.UTC),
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
        val start = date.atTime(startTime).toEpochMilli(zone)
        return Walk(
            id = index + 1L,
            dogId = 1,
            handlers = listOf("Anna"),
            startTime = start,
            endTime = start + (20 + index % 7 * 9) * MINUTE_MILLIS,
            notes = notes[index % notes.size],
            equipment = if (index % 3 == 0) Equipment.COLLAR else Equipment.HARNESS,
            rating = when {
                index % 11 == 10 -> null
                isEvening -> 2 + index % 4
                else -> 5 + index % 3
            },
            behaviourIssues = listOfNotNull(
                pulling.takeIf { isEvening && index % 4 != 0 },
                barking.takeIf { index % 6 == 0 },
                userAdded.takeIf { index % 9 == 0 },
            ),
            stool = Stool(passed = true).takeIf { index % 2 == 0 },
        )
    }
}
