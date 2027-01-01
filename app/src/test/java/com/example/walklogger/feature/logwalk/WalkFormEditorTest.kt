package com.example.walklogger.feature.logwalk

import com.example.walklogger.R
import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.Equipment
import com.example.walklogger.core.model.MedicalConcern
import com.example.walklogger.core.model.OptionalRating
import com.example.walklogger.core.model.Stool
import com.example.walklogger.core.model.StoolAnswer
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolQuantity
import com.example.walklogger.core.model.StoolTexture
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkWeather
import com.example.walklogger.core.model.WeatherCondition
import com.example.walklogger.domain.FetchWalkWeatherUseCase
import com.example.walklogger.domain.LocationPermissionUseCase
import com.example.walklogger.testing.FakeActiveWalkLocationRepository
import com.example.walklogger.testing.FakeBehaviourIssueRepository
import com.example.walklogger.testing.FakeErrorReporter
import com.example.walklogger.testing.FakeLocationRepository
import com.example.walklogger.testing.FakeMedicalConcernRepository
import com.example.walklogger.testing.FakeWeatherRepository
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WalkFormEditorTest {

    private val behaviourIssueRepository = FakeBehaviourIssueRepository()
    private val medicalConcernRepository = FakeMedicalConcernRepository()
    private val shown = mutableListOf<Int>()
    private val logged = mutableListOf<String>()
    private val errorReporter = FakeErrorReporter()
    private val locationRepository = FakeLocationRepository()
    private val weatherRepository = FakeWeatherRepository()
    private val now = Instant.parse("2026-11-09T12:00:00Z")
    private val walk =
        Walk(id = 42, dogId = 7, handlers = listOf("Jonas"), startTime = 1_000, endTime = 2_000)
    private val start = now.minus(Duration.ofHours(2)).toEpochMilli()
    private val end = now.minus(Duration.ofHours(1)).toEpochMilli()
    private val fetched = weatherRepository.weather

    private fun runEditorTest(body: suspend TestScope.(WalkFormEditor) -> Unit) =
        runTest(UnconfinedTestDispatcher()) {
            val fetchWalkWeather =
                FetchWalkWeatherUseCase(
                    locationRepository,
                    weatherRepository,
                    FakeActiveWalkLocationRepository(),
                    errorReporter,
                )
            body(
                WalkFormEditor(
                    backgroundScope,
                    behaviourIssueRepository,
                    medicalConcernRepository,
                    { _, message, log ->
                        shown += message
                        logged += log
                    },
                    errorReporter,
                    fetchWalkWeather,
                    LocationPermissionUseCase(locationRepository),
                    locationRepository,
                ),
            )
        }

    @Test
    fun `starts blank with collar and the stored issues and concerns`() {
        behaviourIssueRepository.addBehaviourIssues("Pulling")
        medicalConcernRepository.addMedicalConcerns("Limping")
        runEditorTest { editor ->
            val form = editor.state.value
            assertNull(form.rating)
            assertNull(form.stool)
            assertEquals(Equipment.COLLAR, form.equipment)
            assertEquals(listOf(BehaviourIssue(1, "Pulling")), form.behaviourIssues)
            assertEquals(listOf(MedicalConcern(1, "Limping")), form.medicalConcerns)
            assertFalse(form.isOptionalRatingsExpanded)
            assertFalse(form.weather.isExpanded)
            assertFalse(form.isBehaviourIssuesExpanded)
            assertFalse(form.isMedicalConcernsExpanded)
        }
    }

    @Test
    fun `optional sections toggle open and closed`() = runEditorTest { editor ->
        editor.toggleOptionalRatings()
        editor.toggleWeather()
        editor.toggleBehaviourIssuesExpanded()
        editor.toggleMedicalConcernsExpanded()
        with(editor.state.value) {
            assertTrue(isOptionalRatingsExpanded)
            assertTrue(weather.isExpanded)
            assertTrue(isBehaviourIssuesExpanded)
            assertTrue(isMedicalConcernsExpanded)
        }
        editor.toggleOptionalRatings()
        editor.toggleWeather()
        editor.toggleBehaviourIssuesExpanded()
        editor.toggleMedicalConcernsExpanded()
        with(editor.state.value) {
            assertFalse(isOptionalRatingsExpanded)
            assertFalse(weather.isExpanded)
            assertFalse(isBehaviourIssuesExpanded)
            assertFalse(isMedicalConcernsExpanded)
        }
    }

    @Test
    fun `an optional rating can be set, replaced, removed and cleared`() = runEditorTest { editor ->
        editor.setOptionalRating(OptionalRating.REACTIVITY, 3)
        editor.setOptionalRating(OptionalRating.DISTRACTION, 7)
        assertEquals(
            mapOf(OptionalRating.REACTIVITY to 3, OptionalRating.DISTRACTION to 7),
            editor.state.value.optionalRatings,
        )
        editor.setOptionalRating(OptionalRating.REACTIVITY, 5)
        editor.setOptionalRating(OptionalRating.DISTRACTION, null)
        assertEquals(mapOf(OptionalRating.REACTIVITY to 5), editor.state.value.optionalRatings)
        editor.clearOptionalRatings()
        assertTrue(editor.state.value.optionalRatings.isEmpty())
    }

    @Test
    fun `stool description only applies after yes, and no drops it`() = runEditorTest { editor ->
        editor.selectStoolQuantity(0, StoolQuantity.SMALL)
        assertNull(editor.state.value.stool)
        editor.selectStoolPassed(true)
        editor.selectStoolQuantity(0, StoolQuantity.LARGE)
        editor.toggleStoolTexture(0, StoolTexture.SOFT)
        editor.toggleStoolColour(0, StoolColour.GREY)
        assertEquals(
            StoolAnswer(
                listOf(
                    Stool(StoolQuantity.LARGE, listOf(StoolTexture.SOFT), listOf(StoolColour.GREY)),
                ),
            ),
            editor.state.value.stool,
        )
        editor.toggleStoolColour(0, StoolColour.GREY)
        editor.selectStoolPassed(true)
        assertEquals(
            StoolAnswer(listOf(Stool(StoolQuantity.LARGE, listOf(StoolTexture.SOFT)))),
            editor.state.value.stool,
        )
        editor.selectStoolPassed(false)
        assertEquals(StoolAnswer(emptyList()), editor.state.value.stool)
        editor.clearStool()
        assertNull(editor.state.value.stool)
    }

    @Test
    fun `yes opens the stool description, done folds it and edit opens it again`() =
        runEditorTest { editor ->
            editor.selectStoolPassed(true)
            assertTrue(editor.state.value.isStoolExpanded)
            editor.selectStoolQuantity(0, StoolQuantity.NORMAL)
            editor.foldStool()
            assertFalse(editor.state.value.isStoolExpanded)
            assertEquals(
                StoolAnswer(listOf(Stool(quantity = StoolQuantity.NORMAL))),
                editor.state.value.stool,
            )
            editor.selectStoolPassed(true)
            assertFalse(editor.state.value.isStoolExpanded)
            editor.expandStool()
            assertTrue(editor.state.value.isStoolExpanded)
        }

    @Test
    fun `issues toggle on and off, clear together, and an added one is stored and selected`() {
        behaviourIssueRepository.addBehaviourIssues("Pulling", "Barking")
        runEditorTest { editor ->
            editor.toggleBehaviourIssue(BehaviourIssue(1, "Pulling"))
            editor.toggleBehaviourIssue(BehaviourIssue(2, "Barking"))
            assertEquals(setOf(1L, 2L), editor.state.value.selectedBehaviourIssueIds)
            editor.toggleBehaviourIssue(BehaviourIssue(1, "Pulling"))
            assertEquals(setOf(2L), editor.state.value.selectedBehaviourIssueIds)
            editor.clearBehaviourIssues()
            assertTrue(editor.state.value.selectedBehaviourIssueIds.isEmpty())
            editor.addBehaviourIssue("  Digging ")
            assertEquals(BehaviourIssue(3, "Digging"), editor.state.value.behaviourIssues.last())
            assertEquals(setOf(3L), editor.state.value.selectedBehaviourIssueIds)
        }
    }

    @Test
    fun `concerns toggle on and off, clear together, and an added one is stored and selected`() {
        medicalConcernRepository.addMedicalConcerns("Limping", "Vomit")
        runEditorTest { editor ->
            editor.toggleMedicalConcern(MedicalConcern(1, "Limping"))
            editor.toggleMedicalConcern(MedicalConcern(2, "Vomit"))
            assertEquals(setOf(1L, 2L), editor.state.value.selectedMedicalConcernIds)
            editor.toggleMedicalConcern(MedicalConcern(1, "Limping"))
            assertEquals(setOf(2L), editor.state.value.selectedMedicalConcernIds)
            editor.clearMedicalConcerns()
            assertTrue(editor.state.value.selectedMedicalConcernIds.isEmpty())
            editor.addMedicalConcern("  Coughing ")
            assertEquals(MedicalConcern(3, "Coughing"), editor.state.value.medicalConcerns.last())
            assertEquals(setOf(3L), editor.state.value.selectedMedicalConcernIds)
        }
    }

    @Test
    fun `notes are cut at the maximum length`() = runEditorTest { editor ->
        editor.setNotes("x".repeat(MAX_NOTES_LENGTH + 1))
        assertEquals(MAX_NOTES_LENGTH, editor.state.value.notes.length)
    }

    @Test
    fun `prefill copies the walk and opens the sections that have content, with the stool folded`() =
        runEditorTest { editor ->
            val stool =
                StoolAnswer(
                    listOf(
                        Stool(
                            quantity = StoolQuantity.NORMAL,
                            colours = listOf(StoolColour.DARK_BROWN),
                        ),
                    ),
                )
            editor.prefillFrom(
                walk.copy(
                    notes = "Muddy",
                    equipment = Equipment.HARNESS,
                    rating = 3,
                    weather = WalkWeather(
                        condition = WeatherCondition.LIGHT_SNOW,
                        temperatureCelsius = -2.0,
                        snowfallCm = 0.3,
                    ),
                    behaviourIssues = listOf(BehaviourIssue(1, "Pulling")),
                    medicalConcerns = listOf(MedicalConcern(4, "Limping")),
                    optionalRatings = mapOf(OptionalRating.RESPONSIVENESS to 4),
                    stool = stool,
                ),
            )
            with(editor.state.value) {
                assertEquals(3, rating)
                assertEquals(Equipment.HARNESS, equipment)
                assertEquals(WeatherCondition.LIGHT_SNOW, weather.condition)
                assertEquals(0.3, weather.fetchedWeather?.snowfallCm)
                assertTrue(weather.isExpanded)
                assertEquals(mapOf(OptionalRating.RESPONSIVENESS to 4), optionalRatings)
                assertTrue(isOptionalRatingsExpanded)
                assertEquals(stool, this.stool)
                assertFalse(isStoolExpanded)
                assertEquals(setOf(1L), selectedBehaviourIssueIds)
                assertTrue(isBehaviourIssuesExpanded)
                assertEquals(setOf(4L), selectedMedicalConcernIds)
                assertTrue(isMedicalConcernsExpanded)
                assertEquals("Muddy", notes)
            }
        }

    @Test
    fun `prefill leaves empty sections closed and keeps the equipment when the walk has none`() =
        runEditorTest { editor ->
            editor.selectEquipment(Equipment.HARNESS)
            editor.prefillFrom(walk)
            with(editor.state.value) {
                assertEquals(Equipment.HARNESS, equipment)
                assertFalse(isOptionalRatingsExpanded)
                assertFalse(weather.isExpanded)
                assertFalse(isBehaviourIssuesExpanded)
                assertFalse(isMedicalConcernsExpanded)
            }
        }

    @Test
    fun `apply writes the form into the walk with trimmed notes and the selected issues and concerns`() {
        behaviourIssueRepository.addBehaviourIssues("Pulling", "Barking")
        medicalConcernRepository.addMedicalConcerns("Limping", "Vomit")
        runEditorTest { editor ->
            editor.setRating(6)
            editor.setOptionalRating(OptionalRating.ENERGY_LEVEL, 2)
            editor.selectStoolPassed(true)
            editor.toggleStoolTexture(0, StoolTexture.FIRM)
            editor.selectEquipment(Equipment.HARNESS)
            editor.onTimesChanged(start, end, autoFetch = true)
            editor.selectCondition(WeatherCondition.CLOUDY)
            editor.toggleBehaviourIssue(BehaviourIssue(2, "Barking"))
            editor.toggleMedicalConcern(MedicalConcern(1, "Limping"))
            editor.setNotes("  Off-lead in the field  ")

            assertEquals(
                walk.copy(
                    notes = "Off-lead in the field",
                    equipment = Equipment.HARNESS,
                    rating = 6,
                    optionalRatings = mapOf(OptionalRating.ENERGY_LEVEL to 2),
                    stool = StoolAnswer(listOf(Stool(textures = listOf(StoolTexture.FIRM)))),
                    weather = fetched.copy(condition = WeatherCondition.CLOUDY),
                    behaviourIssues = listOf(BehaviourIssue(2, "Barking")),
                    medicalConcerns = listOf(MedicalConcern(1, "Limping")),
                ),
                editor.applyTo(walk),
            )
        }
    }

    @Test
    fun `a failed add says so and selects nothing`() = runEditorTest { editor ->
        behaviourIssueRepository.failures.failWrites = true
        medicalConcernRepository.failures.failWrites = true
        editor.addBehaviourIssue("Digging")
        editor.addMedicalConcern("Itching")
        assertTrue(editor.state.value.selectedBehaviourIssueIds.isEmpty())
        assertTrue(editor.state.value.selectedMedicalConcernIds.isEmpty())
        assertEquals(listOf(R.string.error_add_name, R.string.error_add_name), shown)
        assertEquals(
            listOf("Failed to add behaviour issue", "Failed to add medical concern"),
            logged,
        )
    }
}
