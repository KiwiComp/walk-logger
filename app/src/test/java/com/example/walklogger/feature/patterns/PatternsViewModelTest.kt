package com.example.walklogger.feature.patterns

import app.cash.turbine.test
import com.example.walklogger.core.model.Dog
import com.example.walklogger.core.model.Walk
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
            clock,
        )
    }

    private fun walk(id: Long, daysAgo: Long, dogId: Long = 1): Walk {
        val start = today.minusDays(daysAgo).atTime(9, 0)
        return Walk(
            id = id,
            dogId = dogId,
            handlers = listOf("Kim"),
            startTime = start.toInstant(ZoneOffset.UTC).toEpochMilli(),
            endTime = start.plusMinutes(30).toInstant(ZoneOffset.UTC).toEpochMilli(),
            rating = 5,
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
            assertEquals(1, overview.previousStats?.walkCount)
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
            assertNull(expectMostRecentItem().overview?.previousStats)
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
}
