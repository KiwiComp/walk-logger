package com.example.walklogger.core.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.walklogger.core.database.WalkLoggerDatabase
import com.example.walklogger.core.database.entity.BehaviourIssueEntity
import com.example.walklogger.core.database.entity.MedicalConcernEntity
import com.example.walklogger.core.database.entity.RoutePointEntity
import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.Equipment
import com.example.walklogger.core.model.MedicalConcern
import com.example.walklogger.core.model.OptionalRating
import com.example.walklogger.core.model.Stool
import com.example.walklogger.core.model.StoolAnswer
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolQuantity
import com.example.walklogger.core.model.StoolSpecialCase
import com.example.walklogger.core.model.StoolTexture
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkWeather
import com.example.walklogger.core.model.WeatherCondition
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DefaultWalkRepositoryTest {

    private lateinit var database: WalkLoggerDatabase
    private lateinit var repository: DefaultWalkRepository

    private val now = Instant.parse("2026-09-12T07:05:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)

    private val pulling = BehaviourIssue(id = 1, name = "Pulling")
    private val barking = BehaviourIssue(id = 2, name = "Barking")
    private val limping = MedicalConcern(id = 1, name = "Limping")
    private val vomit = MedicalConcern(id = 2, name = "Vomit")

    private val pastWalk = Walk(
        id = 99,
        dogId = 7,
        handlers = listOf("Anna", "Jonas"),
        startTime = 1_000,
        endTime = 2_500,
        notes = "Pulled at the gate",
        equipment = Equipment.COLLAR,
        rating = 5,
        weather = WalkWeather(
            condition = WeatherCondition.PARTLY_CLOUDY,
            isDay = false,
            temperatureCelsius = -4.5,
            rainMm = 0.0,
            snowfallCm = 0.2,
            windSpeedMs = 6.1,
            windGustsMs = 11.3,
        ),
        behaviourIssues = listOf(pulling, barking),
        medicalConcerns = listOf(limping, vomit),
        optionalRatings = mapOf(OptionalRating.REACTIVITY to 2, OptionalRating.DISTRACTION to 6),
        stool = StoolAnswer(
            listOf(
                Stool(
                    quantity = StoolQuantity.SMALL,
                    textures = listOf(StoolTexture.MUSHY),
                    colours = listOf(StoolColour.GREEN),
                ),
                Stool(
                    textures = listOf(StoolTexture.HARD, StoolTexture.FIRM),
                    specialCases = listOf(StoolSpecialCase.MUCUS),
                ),
            ),
        ),
    )

    @Before
    fun setUp() = runBlocking {
        database =
            Room.inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                WalkLoggerDatabase::class.java,
            ).build()
        repository = DefaultWalkRepository(database.walkDao(), clock, Dispatchers.IO)
        listOf(pulling, barking).forEach {
            database.behaviourIssueDao().insertBehaviourIssue(
                BehaviourIssueEntity(id = it.id, name = it.name),
            )
        }
        listOf(limping, vomit).forEach {
            database.medicalConcernDao().insertMedicalConcern(
                MedicalConcernEntity(id = it.id, name = it.name),
            )
        }
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun logWalk_storesEveryFieldAndAssignsItsOwnId() = runBlocking {
        val id = repository.logWalk(pastWalk)

        val stored = repository.observeWalk(id).first()!!
        assertEquals(pastWalk.copy(id = id), stored)
        assertEquals(id, repository.observeWalks().first().single().id)
    }

    @Test
    fun logWalk_keepsAnUnansweredAndANoStoolApart() = runBlocking {
        val unanswered = repository.logWalk(pastWalk.copy(stool = null))
        val no = repository.logWalk(pastWalk.copy(stool = StoolAnswer(emptyList())))

        assertNull(repository.observeWalk(unanswered).first()!!.stool)
        assertEquals(StoolAnswer(emptyList()), repository.observeWalk(no).first()!!.stool)
    }

    @Test
    fun logWalk_ignoresTheGivenId() = runBlocking {
        val first = repository.logWalk(pastWalk)
        val second = repository.logWalk(pastWalk)

        assertTrue(first != second)
        assertEquals(2, repository.observeWalks().first().size)
    }

    @Test
    fun logWalk_rejectsAWalkWithoutEndTime() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.logWalk(pastWalk.copy(endTime = null)) }
        }
    }

    @Test
    fun updateWalk_replacesTheStools() = runBlocking {
        val id = repository.logWalk(pastWalk)
        val kept = StoolAnswer(pastWalk.stool!!.stools.drop(1))

        repository.updateWalk(pastWalk.copy(id = id, stool = kept))

        assertEquals(kept, repository.observeWalk(id).first()!!.stool)
    }

    @Test
    fun loggedWalk_isNotTheActiveWalk() = runBlocking {
        repository.logWalk(pastWalk)

        assertNull(repository.observeActiveWalk().first())
    }

    @Test
    fun startWalk_thenEndWalk_stampsBothTimesAndStoresTheLastAnswers() = runBlocking {
        val id = repository.startWalk(
            dogId = 7,
            handlers = listOf("Anna"),
            equipment = Equipment.HARNESS,
        )
        val active = repository.observeActiveWalk().first()!!
        assertEquals(id, active.id)
        assertEquals(now.toEpochMilli(), active.startTime)

        val stool = StoolAnswer(listOf(Stool(textures = listOf(StoolTexture.SOFT))))
        repository.endWalk(id, notes = "Pulled at the gate", stool = stool)

        assertNull(repository.observeActiveWalk().first())
        val ended = repository.observeWalk(id).first()!!
        assertEquals(now.toEpochMilli(), ended.endTime)
        assertEquals("Pulled at the gate", ended.notes)
        assertEquals(stool, ended.stool)
    }

    @Test
    fun updateStool_storesAndClearsTheAnswerOfAnActiveWalk() = runBlocking {
        val id = repository.startWalk(
            dogId = 7,
            handlers = listOf("Anna"),
            equipment = Equipment.HARNESS,
        )
        val stool =
            StoolAnswer(
                listOf(
                    Stool(
                        textures = listOf(StoolTexture.SOFT),
                        specialCases = listOf(StoolSpecialCase.WHITE_SPECKS),
                    ),
                ),
            )

        repository.updateStool(id, stool)
        assertEquals(stool, repository.observeWalk(id).first()!!.stool)

        repository.updateStool(id, null)
        assertNull(repository.observeWalk(id).first()!!.stool)
    }

    @Test
    fun updateWalk_replacesTheTickedIssues() = runBlocking {
        val id = repository.logWalk(pastWalk)

        repository.updateWalk(pastWalk.copy(id = id, behaviourIssues = listOf(barking)))

        assertEquals(listOf(barking), repository.observeWalk(id).first()!!.behaviourIssues)
    }

    @Test
    fun updateWalk_replacesTheTickedConcerns() = runBlocking {
        val id = repository.logWalk(pastWalk)

        repository.updateWalk(pastWalk.copy(id = id, medicalConcerns = listOf(vomit)))

        assertEquals(listOf(vomit), repository.observeWalk(id).first()!!.medicalConcerns)
    }

    @Test
    fun updateWalk_onAnotherDate_movesOnlyItsRouteByWholeDays() = runBlocking {
        val id = repository.logWalk(pastWalk)
        val otherId = repository.logWalk(pastWalk)
        addRoutePoints(id, 1_200, 2_000)
        addRoutePoints(otherId, 1_200)

        repository.updateWalk(
            pastWalk.copy(id = id, startTime = 1_000 + 2 * DAY, endTime = 2_500 + 2 * DAY),
        )

        assertEquals(listOf(1_200 + 2 * DAY, 2_000 + 2 * DAY), routeTimes(id))
        assertEquals(listOf(1_200L), routeTimes(otherId))
    }

    @Test
    fun updateWalk_withNewTimesOnTheSameDate_leavesItsRouteAlone() = runBlocking {
        val id = repository.logWalk(pastWalk)
        addRoutePoints(id, 1_200, 2_000)

        repository.updateWalk(pastWalk.copy(id = id, startTime = 1_500, endTime = 3_000))

        assertEquals(listOf(1_200L, 2_000L), routeTimes(id))
    }

    @Test
    fun deleteWalk_removesItAndItsIssueAndConcernRows() = runBlocking {
        val id = repository.logWalk(pastWalk)

        repository.deleteWalk(id)

        assertNull(repository.observeWalk(id).first())
        database.query("SELECT COUNT(*) FROM walk_behaviour_issues", null).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(0, cursor.getInt(0))
        }
        database.query("SELECT COUNT(*) FROM walk_medical_concerns", null).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(0, cursor.getInt(0))
        }
    }

    private suspend fun addRoutePoints(walkId: Long, vararg times: Long) = times.forEach {
        database.routePointDao().insertPoint(
            RoutePointEntity(walkId = walkId, time = it, latitude = 59.0, longitude = 18.0),
        )
    }

    private suspend fun routeTimes(walkId: Long): List<Long> =
        database.routePointDao().observeRoute(walkId).first().map { it.time }

    private companion object {
        const val DAY = 86_400_000L
    }
}
