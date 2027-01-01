package com.example.walklogger.core.data

import com.example.walklogger.core.database.WalkWithDetails
import com.example.walklogger.core.database.entity.BehaviourIssueEntity
import com.example.walklogger.core.database.entity.DogEntity
import com.example.walklogger.core.database.entity.MedicalConcernEntity
import com.example.walklogger.core.database.entity.RoutePointEntity
import com.example.walklogger.core.database.entity.StoolEventEntity
import com.example.walklogger.core.database.entity.WalkEntity
import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.Coordinates
import com.example.walklogger.core.model.Dog
import com.example.walklogger.core.model.MedicalConcern
import com.example.walklogger.core.model.OptionalRating
import com.example.walklogger.core.model.RoutePoint
import com.example.walklogger.core.model.Stool
import com.example.walklogger.core.model.StoolAnswer
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkWeather
import java.time.LocalDate

// Entity <-> domain model mapping. Keeps Room types out of the rest of the app.

internal fun WalkWithDetails.toModel(): Walk = walk.toModel(
    behaviourIssues = behaviourIssues.sortedBy { it.id }.map { it.toModel() },
    medicalConcerns = medicalConcerns.sortedBy { it.id }.map { it.toModel() },
    stools = stools.sortedBy { it.id },
)

internal fun WalkEntity.toModel(
    behaviourIssues: List<BehaviourIssue> = emptyList(),
    medicalConcerns: List<MedicalConcern> = emptyList(),
    stools: List<StoolEventEntity> = emptyList(),
): Walk = Walk(
    id = id,
    dogId = dogId,
    handlers = handlers,
    startTime = startTime,
    endTime = endTime,
    notes = notes,
    equipment = equipment,
    rating = rating,
    weather = WalkWeather(
        condition = weatherCondition,
        isDay = weatherIsDay ?: true,
        temperatureCelsius = temperatureCelsius,
        rainMm = rainMm,
        snowfallCm = snowfallCm,
        windSpeedMs = windSpeedMs,
        windGustsMs = windGustsMs,
    ).takeUnless { it.isEmpty },
    behaviourIssues = behaviourIssues,
    medicalConcerns = medicalConcerns,
    optionalRatings = buildMap {
        reactivity?.let { put(OptionalRating.REACTIVITY, it) }
        energyLevel?.let { put(OptionalRating.ENERGY_LEVEL, it) }
        responsiveness?.let { put(OptionalRating.RESPONSIVENESS, it) }
        engagement?.let { put(OptionalRating.ENGAGEMENT, it) }
        distraction?.let { put(OptionalRating.DISTRACTION, it) }
    },
    stool = stoolPassed?.let {
        StoolAnswer(
            stools.map {
                Stool(
                    quantity = it.quantity,
                    textures = it.textures.orEmpty(),
                    colours = it.colours.orEmpty(),
                    specialCases = it.specialCases.orEmpty(),
                )
            },
        )
    },
)

internal fun Walk.toEntity(): WalkEntity = WalkEntity(
    id = id,
    dogId = dogId,
    handlers = handlers,
    startTime = startTime,
    endTime = endTime,
    notes = notes,
    equipment = equipment,
    rating = rating,
    weatherCondition = weather?.condition,
    weatherIsDay = weather?.isDay,
    temperatureCelsius = weather?.temperatureCelsius,
    rainMm = weather?.rainMm,
    snowfallCm = weather?.snowfallCm,
    windSpeedMs = weather?.windSpeedMs,
    windGustsMs = weather?.windGustsMs,
    reactivity = optionalRatings[OptionalRating.REACTIVITY],
    energyLevel = optionalRatings[OptionalRating.ENERGY_LEVEL],
    responsiveness = optionalRatings[OptionalRating.RESPONSIVENESS],
    engagement = optionalRatings[OptionalRating.ENGAGEMENT],
    distraction = optionalRatings[OptionalRating.DISTRACTION],
    stoolPassed = stool?.passed,
)

internal fun Walk.toStoolEvents(): List<StoolEventEntity> = stool?.stools.orEmpty().toEntities(id)

internal fun List<Stool>.toEntities(walkId: Long): List<StoolEventEntity> = map {
    StoolEventEntity(
        walkId = walkId,
        quantity = it.quantity,
        textures = it.textures,
        colours = it.colours,
        specialCases = it.specialCases,
    )
}

internal fun BehaviourIssueEntity.toModel(): BehaviourIssue =
    BehaviourIssue(id = id, name = name, key = key)

internal fun MedicalConcernEntity.toModel(): MedicalConcern =
    MedicalConcern(id = id, name = name, key = key)

internal fun DogEntity.toModel(): Dog = Dog(
    id = id,
    name = name,
    breed = breed,
    birthDate = birthDate?.let(LocalDate::ofEpochDay),
    weightKg = weightKg,
    isDeleted = isHidden,
)

internal fun RoutePointEntity.toModel(): RoutePoint =
    RoutePoint(time = time, coordinates = Coordinates(latitude, longitude))

internal fun RoutePoint.toEntity(walkId: Long): RoutePointEntity = RoutePointEntity(
    walkId = walkId,
    time = time,
    latitude = coordinates.latitude,
    longitude = coordinates.longitude,
)
