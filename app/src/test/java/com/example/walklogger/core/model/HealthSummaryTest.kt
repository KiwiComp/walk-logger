package com.example.walklogger.core.model

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HealthSummaryTest {

    private val zone = ZoneId.of("Europe/Stockholm")
    private val day = LocalDate.of(2026, 9, 12)

    private val limping = MedicalConcern(id = 1, name = "Limping")
    private val vomit = MedicalConcern(id = 2, name = "Vomit")
    private val scooting = MedicalConcern(id = 3, name = "Scooting")

    private fun walk(
        date: LocalDate = day,
        concerns: List<MedicalConcern> = emptyList(),
        stool: StoolAnswer? = null,
        hour: Int = 9,
    ): Walk {
        val start = date.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()
        return Walk(
            id = 1,
            dogId = 1,
            handlers = listOf("Anna"),
            startTime = start,
            endTime = start + 1,
            medicalConcerns = concerns,
            stool = stool,
        )
    }

    @Test
    fun `concerns come with their last date, the most common first and then the most recent`() {
        val health = listOf(
            walk(day.minusDays(1), listOf(limping)),
            walk(day.minusDays(5), listOf(limping, vomit)),
            walk(day.minusDays(2), listOf(scooting)),
        ).healthSummary(zone)
        assertEquals(
            listOf(
                ConcernCount(limping, walkCount = 2, lastDate = day.minusDays(1)),
                ConcernCount(scooting, walkCount = 1, lastDate = day.minusDays(2)),
                ConcernCount(vomit, walkCount = 1, lastDate = day.minusDays(5)),
            ),
            health.concerns,
        )
    }

    @Test
    fun `the last date is the local day of a walk right after midnight`() {
        val health = listOf(walk(day, listOf(limping), hour = 0)).healthSummary(zone)
        assertEquals(day, health.concerns.single().lastDate)
    }

    @Test
    fun `stools are averaged over the days with walks, also those without any stool`() {
        val passed = StoolAnswer(listOf(Stool()))
        val health = listOf(
            walk(day, stool = passed, hour = 7),
            walk(day, stool = passed, hour = 12),
            walk(day, stool = passed, hour = 18),
            walk(day.minusDays(1), stool = StoolAnswer(emptyList())),
            walk(day.minusDays(9), stool = null),
            walk(day.minusDays(10), stool = passed),
        ).healthSummary(zone)
        assertEquals(1.0, health.averageStoolsPerDay)
    }

    @Test
    fun `every stool of a walk counts, with its textures`() {
        val twice = StoolAnswer(
            listOf(
                Stool(textures = listOf(StoolTexture.FIRM)),
                Stool(textures = listOf(StoolTexture.FIRM, StoolTexture.SOFT)),
            ),
        )
        val health = listOf(walk(stool = twice)).healthSummary(zone)
        assertEquals(2.0, health.averageStoolsPerDay)
        assertEquals(mapOf(StoolTexture.FIRM to 2, StoolTexture.SOFT to 1), health.stoolTextures)
    }

    @Test
    fun `walks without any stool have no average`() {
        val health = listOf(walk(stool = StoolAnswer(emptyList())), walk()).healthSummary(zone)
        assertNull(health.averageStoolsPerDay)
    }

    @Test
    fun `textures go from hard to liquid, leaving out stools without one`() {
        val health = listOf(
            walk(stool = StoolAnswer(listOf(Stool(textures = listOf(StoolTexture.LIQUID))))),
            walk(stool = StoolAnswer(listOf(Stool(textures = listOf(StoolTexture.FIRM))))),
            walk(stool = StoolAnswer(listOf(Stool(textures = listOf(StoolTexture.FIRM))))),
            walk(stool = StoolAnswer(listOf(Stool()))),
        ).healthSummary(zone)
        assertEquals(
            listOf(StoolTexture.FIRM to 2, StoolTexture.LIQUID to 1),
            health.stoolTextures.toList(),
        )
    }
}
