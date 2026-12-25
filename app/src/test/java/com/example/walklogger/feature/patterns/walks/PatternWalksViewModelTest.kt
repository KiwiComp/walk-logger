package com.example.walklogger.feature.patterns.walks

import app.cash.turbine.test
import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.Dog
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.model.WalkPeriod
import com.example.walklogger.domain.ObserveWalkHistoryUseCase
import com.example.walklogger.testing.FakeDogRepository
import com.example.walklogger.testing.FakeWalkRepository
import com.example.walklogger.testing.MainDispatcherRule
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class PatternWalksViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val today = LocalDate.of(2026, 9, 12)
    private val clock = Clock.fixed(today.atTime(15, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
    private val walkRepository = FakeWalkRepository()
    private val dogRepository = FakeDogRepository()

    private val pulling = BehaviourIssue(id = 1, name = "Pulling")
    private val barking = BehaviourIssue(id = 2, name = "Barking")

    @Before
    fun setUp() {
        dogRepository.addDogs(Dog(id = 1, name = "Mira"))
    }

    private fun viewModel(filter: WalkFilter = WalkFilter()) = PatternWalksViewModel(
        filter = filter,
        criterion = WalkCriterion.WithBehaviour(pulling),
        observeWalkHistory = ObserveWalkHistoryUseCase(walkRepository, dogRepository),
        clock = clock,
    )

    private fun walk(id: Long, daysAgo: Long, vararg issues: BehaviourIssue, hour: Int = 9): Walk {
        val start = today.minusDays(daysAgo).atTime(hour, 0)
        return Walk(
            id = id,
            dogId = 1,
            handlers = listOf("Kim"),
            startTime = start.toInstant(ZoneOffset.UTC).toEpochMilli(),
            endTime = start.plusMinutes(30).toInstant(ZoneOffset.UTC).toEpochMilli(),
            behaviourIssues = issues.toList(),
        )
    }

    private fun PatternWalksUiState.walkIdsByDate() =
        checkNotNull(days).map { day -> day.date to day.walks.map { it.id } }

    @Test
    fun `the period's walks with the behaviour are listed by day with the newest day first`() =
        runTest {
            walkRepository.addWalks(
                walk(id = 1, daysAgo = 3, pulling),
                walk(id = 2, daysAgo = 0, pulling, hour = 12),
                walk(id = 3, daysAgo = 0, pulling, hour = 8),
                walk(id = 4, daysAgo = 0, barking),
                walk(id = 5, daysAgo = 7, pulling),
            )
            viewModel(WalkFilter(WalkPeriod.LAST_7_DAYS)).uiState.test {
                assertEquals(
                    listOf(today to listOf(3L, 2L), today.minusDays(3) to listOf(1L)),
                    expectMostRecentItem().walkIdsByDate(),
                )
            }
        }

    @Test
    fun `a behaviour in the filter has to be noted along with the one opened`() = runTest {
        walkRepository.addWalks(
            walk(id = 1, daysAgo = 0, pulling),
            walk(id = 2, daysAgo = 0, barking),
            walk(id = 3, daysAgo = 0, pulling, barking),
        )
        val filter = WalkFilter(criteria = setOf(WalkCriterion.WithBehaviour(barking)))
        viewModel(filter).uiState.test {
            assertEquals(listOf(today to listOf(3L)), expectMostRecentItem().walkIdsByDate())
        }
    }

    @Test
    fun `a walk edited or deleted from the list leaves it`() = runTest {
        walkRepository.addWalks(
            walk(id = 1, daysAgo = 0, pulling),
            walk(id = 2, daysAgo = 0, pulling),
        )
        viewModel().uiState.test {
            walkRepository.updateWalk(walk(id = 1, daysAgo = 0))
            assertEquals(listOf(today to listOf(2L)), expectMostRecentItem().walkIdsByDate())
            walkRepository.deleteWalk(2)
            assertEquals(emptyList<PatternWalksDayUiState>(), expectMostRecentItem().days)
        }
    }

    @Test
    fun `only days a year back or more show their year`() = runTest {
        walkRepository.addWalks(
            walk(id = 1, daysAgo = 10, pulling),
            walk(id = 2, daysAgo = 400, pulling),
        )
        viewModel(WalkFilter(WalkPeriod.ALL)).uiState.test {
            assertEquals(listOf(false, true), expectMostRecentItem().days?.map { it.showsYear })
        }
    }
}
