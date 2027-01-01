package com.example.walklogger.core.model

import java.time.LocalDate
import java.time.ZoneId

data class HealthSummary(
    /** The most common first, then the most recent. */
    val concerns: List<ConcernCount>,
    /** Over the days with walks, since a day without any says nothing. Null when no stool was noted. */
    val averageStoolsPerDay: Double?,
    /** Only the textures that were noted, from hard to liquid. */
    val stoolTextures: Map<StoolTexture, Int>,
)

data class ConcernCount(val concern: MedicalConcern, val walkCount: Int, val lastDate: LocalDate)

fun List<Walk>.healthSummary(zone: ZoneId): HealthSummary {
    val stoolCount = sumOf { walk -> walk.stool?.stools?.size ?: 0 }
    val dayCount = distinctBy { it.startDate(zone) }.size
    val textures = flatMap { walk -> walk.stool?.stools.orEmpty().flatMap { it.textures } }
        .groupingBy { it }.eachCount()
    return HealthSummary(
        concerns = flatMap { walk -> walk.medicalConcerns.map { it to walk.startDate(zone) } }
            .groupBy({ (concern, _) -> concern }, { (_, date) -> date })
            .map { (concern, dates) -> ConcernCount(concern, dates.size, dates.max()) }
            .sortedWith(
                compareByDescending<ConcernCount> { it.walkCount }
                    .thenByDescending { it.lastDate }
                    .thenBy { it.concern.id },
            ),
        averageStoolsPerDay = if (stoolCount == 0) null else stoolCount.toDouble() / dayCount,
        stoolTextures = textures.toSortedMap(),
    )
}
