package com.example.walklogger.feature.patterns

import app.cash.turbine.test
import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.Dog
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.core.model.WalkPeriod
import com.example.walklogger.domain.ObserveWalkHistoryUseCase
import com.example.walklogger.testing.FakeBehaviourIssueRepository
import com.example.walklogger.testing.FakeDogRepository
import com.example.walklogger.testing.FakeMedicalConcernRepository
import com.example.walklogger.testing.FakeWalkRepository
import com.example.walklogger.testing.MainDispatcherRule
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PatternsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val today = LocalDate.of(2026, 9, 12)
    private val clock = Clock.fixed(today.atTime(15, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
    private val walkRepository = FakeWalkRepository()
    private val dogRepository = FakeDogRepository()

    /** Lazy so viewModelScope picks up the rule's Main dispatcher. */
    private val viewModel by lazy {
        PatternsViewModel(
            ObserveWalkHistoryUseCase(walkRepository, dogRepository),
            dogRepository,
            FakeBehaviourIssueRepository(),
            FakeMedicalConcernRepository(),
            clock,
        )
    }

    private fun walk(
        id: Long,
        daysAgo: Long,
        dogId: Long = 1,
        handlers: List<String> = listOf("Kim"),
        rating: Int = 5,
        behaviourIssues: List<BehaviourIssue> = emptyList(),
    ): Walk {
        val start = today.minusDays(daysAgo).atTime(9, 0)
        return Walk(
            id = id,
            dogId = dogId,
            handlers = handlers,
            startTime = start.toInstant(ZoneOffset.UTC).toEpochMilli(),
            endTime = start.plusMinutes(30).toInstant(ZoneOffset.UTC).toEpochMilli(),
            rating = rating,
            behaviourIssues = behaviourIssues,
        )
    }

    @Test
    fun `badge is hidden until a dog is registered`() = runTest {
        viewModel.uiState.test {
            assertNull(expectMostRecentItem().activeDogName)
            dogRepository.addDogs(Dog(id = 1, name = "Mira"))
            assertEquals("Mira", expectMostRecentItem().activeDogName)
        }
    }

    @Test
    fun `a deleted active dog is flagged`() = runTest {
        dogRepository.addDogs(Dog(id = 1, name = "Mira", isDeleted = true))
        dogRepository.setActiveDog(1)
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals("Mira", state.activeDogName)
            assertEquals(true, state.isActiveDogDeleted)
        }
    }

    @Test
    fun `the active dog's last 30 days are compared with the 30 before`() = runTest {
        dogRepository.addDogs(Dog(id = 1, name = "Mira"))
        walkRepository.addWalks(
            walk(id = 1, daysAgo = 0),
            walk(id = 2, daysAgo = 29),
            walk(id = 3, daysAgo = 30),
            walk(id = 4, daysAgo = 0, dogId = 2),
        )
        viewModel.uiState.test {
            val overview = checkNotNull(expectMostRecentItem().overview)
            assertEquals(2, overview.stats.walkCount)
            val comparison = overview.comparison as StatsComparison.PreviousPeriod
            assertEquals(1, comparison.stats.walkCount)
        }
    }

    @Test
    fun `an empty period is told apart from a dog without walks`() = runTest {
        dogRepository.addDogs(Dog(id = 1, name = "Mira"))
        walkRepository.addWalks(walk(id = 1, daysAgo = 20))
        viewModel.uiState.test {
            viewModel.setFilter(WalkFilter(WalkPeriod.LAST_7_DAYS))
            val state = expectMostRecentItem()
            assertEquals(0, state.overview?.stats?.walkCount)
            assertTrue(state.hasWalks)
        }
    }

    @Test
    fun `there is no comparison without walks in the period before`() = runTest {
        dogRepository.addDogs(Dog(id = 1, name = "Mira"))
        walkRepository.addWalks(walk(id = 1, daysAgo = 0))
        viewModel.uiState.test {
            assertNull(expectMostRecentItem().overview?.comparison)
        }
    }

    @Test
    fun `all time starts the chart at the first walk`() = runTest {
        dogRepository.addDogs(Dog(id = 1, name = "Mira"))
        walkRepository.addWalks(walk(id = 1, daysAgo = 0), walk(id = 2, daysAgo = 200))
        viewModel.uiState.test {
            viewModel.setFilter(WalkFilter(WalkPeriod.ALL))
            val trend = checkNotNull(expectMostRecentItem().overview).ratingTrend
            assertEquals(today.minusDays(200), trend.firstDay)
            assertEquals(today, trend.lastDay)
        }
    }

    @Test
    fun `filtered walks are compared with every walk in the period`() = runTest {
        dogRepository.addDogs(Dog(id = 1, name = "Mira"))
        walkRepository.addWalks(
            walk(id = 1, daysAgo = 0, rating = 7),
            walk(id = 2, daysAgo = 1, rating = 2),
            walk(id = 3, daysAgo = 40, rating = 7),
        )
        viewModel.uiState.test {
            viewModel.setFilter(WalkFilter(criteria = setOf(WalkCriterion.Rated(7))))
            val overview = checkNotNull(expectMostRecentItem().overview)
            assertEquals(1, overview.stats.walkCount)
            val comparison = overview.comparison as StatsComparison.AllInPeriod
            assertEquals(2, comparison.stats.walkCount)
            assertEquals(listOf(7), overview.ratingTrend.walks.map { it.rating.toInt() })
            assertEquals(listOf(2), overview.otherRatings.map { it.rating.toInt() })
        }
    }

    @Test
    fun `the handlers to choose from are those who walked the active dog in any period`() =
        runTest {
            dogRepository.addDogs(Dog(id = 1, name = "Mira"))
            walkRepository.addWalks(
                walk(id = 1, daysAgo = 0, handlers = listOf("Kim", "anna")),
                walk(id = 2, daysAgo = 200, handlers = listOf("Elin", "Kim")),
                walk(id = 3, daysAgo = 0, dogId = 2, handlers = listOf("Jonas")),
            )
            viewModel.uiState.test {
                assertEquals(
                    listOf("anna", "Elin", "Kim"),
                    expectMostRecentItem().filterOptions.handlers,
                )
            }
        }

    @Test
    fun `a filtered behaviour is left out of the shares only when it is the only one`() = runTest {
        val pulling = BehaviourIssue(id = 1, name = "Pulling")
        val barking = BehaviourIssue(id = 2, name = "Barking")
        dogRepository.addDogs(Dog(id = 1, name = "Mira"))
        walkRepository.addWalks(
            walk(id = 1, daysAgo = 0, behaviourIssues = listOf(pulling, barking)),
            walk(id = 2, daysAgo = 0, behaviourIssues = listOf(pulling)),
        )
        viewModel.uiState.test {
            val onlyPulling = WalkFilter().toggle(WalkCriterion.WithBehaviour(pulling))
            viewModel.setFilter(onlyPulling)
            assertEquals(
                listOf(barking),
                expectMostRecentItem().overview?.behaviours?.map { it.issue },
            )
            viewModel.setFilter(onlyPulling.toggle(WalkCriterion.WithBehaviour(barking)))
            assertEquals(
                listOf(pulling, barking),
                expectMostRecentItem().overview?.behaviours?.map { it.issue },
            )
        }
    }
}
