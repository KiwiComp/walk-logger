package com.example.walklogger.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.walklogger.core.database.entity.StoolEventEntity
import com.example.walklogger.core.database.entity.WalkBehaviourIssueEntity
import com.example.walklogger.core.database.entity.WalkEntity
import com.example.walklogger.core.database.entity.WalkMedicalConcernEntity
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolQuantity
import com.example.walklogger.core.model.StoolSpecialCase
import com.example.walklogger.core.model.StoolTexture
import kotlinx.coroutines.flow.Flow

@Dao
interface WalkDao {

    @Transaction
    @Query("SELECT * FROM walks ORDER BY startTime DESC")
    fun observeWalks(): Flow<List<WalkWithDetails>>

    @Transaction
    @Query("SELECT * FROM walks WHERE id = :id")
    fun observeWalk(id: Long): Flow<WalkWithDetails?>

    @Transaction
    @Query("SELECT * FROM walks WHERE endTime IS NULL LIMIT 1")
    fun observeActiveWalk(): Flow<WalkWithDetails?>

    @Insert
    suspend fun insertWalk(walk: WalkEntity): Long

    /** Inserts the walk with its issues, concerns and stools as one unit. */
    @Transaction
    suspend fun insertWalk(
        walk: WalkEntity,
        behaviourIssueIds: List<Long>,
        medicalConcernIds: List<Long>,
        stools: List<StoolEventEntity>,
    ): Long {
        val id = insertWalk(walk)
        if (stools.isNotEmpty()) insertStools(stools.map { it.copy(walkId = id) })
        insertWalkBehaviourIssues(
            behaviourIssueIds.map {
                WalkBehaviourIssueEntity(walkId = id, behaviourIssueId = it)
            },
        )
        insertWalkMedicalConcerns(
            medicalConcernIds.map {
                WalkMedicalConcernEntity(walkId = id, medicalConcernId = it)
            },
        )
        return id
    }

    @Update
    suspend fun updateWalkRow(walk: WalkEntity)

    @Query("SELECT startTime FROM walks WHERE id = :id")
    suspend fun getStartTime(id: Long): Long?

    @Query("UPDATE walk_route_points SET time = time + :shiftMillis WHERE walkId = :walkId")
    suspend fun shiftRoute(walkId: Long, shiftMillis: Long)

    /**
     * Replaces the walk row with its ticked issues, concerns and stools as one unit, moving its route points
     * by [routeShiftMillis] in the same transaction so the walk and its route never end up on different days.
     */
    @Transaction
    suspend fun updateWalk(
        walk: WalkEntity,
        behaviourIssueIds: List<Long>,
        medicalConcernIds: List<Long>,
        stools: List<StoolEventEntity>,
        routeShiftMillis: Long,
    ) {
        updateWalkRow(walk)
        if (routeShiftMillis != 0L) shiftRoute(walk.id, routeShiftMillis)
        deleteStools(walk.id)
        if (stools.isNotEmpty()) insertStools(stools.map { it.copy(walkId = walk.id) })
        deleteWalkBehaviourIssues(walk.id)
        insertWalkBehaviourIssues(
            behaviourIssueIds.map {
                WalkBehaviourIssueEntity(walkId = walk.id, behaviourIssueId = it)
            },
        )
        deleteWalkMedicalConcerns(walk.id)
        insertWalkMedicalConcerns(
            medicalConcernIds.map {
                WalkMedicalConcernEntity(walkId = walk.id, medicalConcernId = it)
            },
        )
    }

    @Insert
    suspend fun insertWalkBehaviourIssues(behaviourIssues: List<WalkBehaviourIssueEntity>)

    @Query("DELETE FROM walk_behaviour_issues WHERE walkId = :walkId")
    suspend fun deleteWalkBehaviourIssues(walkId: Long)

    @Insert
    suspend fun insertWalkMedicalConcerns(medicalConcerns: List<WalkMedicalConcernEntity>)

    @Query("DELETE FROM walk_medical_concerns WHERE walkId = :walkId")
    suspend fun deleteWalkMedicalConcerns(walkId: Long)

    @Query("UPDATE walks SET notes = :notes WHERE id = :id")
    suspend fun updateNotes(id: Long, notes: String)

    @Query("UPDATE walks SET stoolPassed = :passed WHERE id = :id")
    suspend fun updateStoolPassed(id: Long, passed: Boolean?)

    @Query("DELETE FROM stool_events WHERE walkId = :walkId")
    suspend fun deleteStools(walkId: Long)

    @Insert
    suspend fun insertStools(stools: List<StoolEventEntity>)

    /** Stores the stool answer and its stools as one unit. */
    @Transaction
    suspend fun replaceStool(id: Long, passed: Boolean?, stools: List<StoolEventEntity>) {
        updateStoolPassed(id, passed)
        deleteStools(id)
        if (stools.isNotEmpty()) insertStools(stools.map { it.copy(walkId = id) })
    }

    @Query("UPDATE walks SET endTime = :endTime WHERE id = :id")
    suspend fun updateEndTime(id: Long, endTime: Long)

    /** Stores the last note and stool answer together with the end time, so a walk never ends half-saved. */
    @Transaction
    suspend fun endWalk(
        id: Long,
        notes: String,
        passed: Boolean?,
        stools: List<StoolEventEntity>,
        endTime: Long,
    ) {
        updateNotes(id, notes)
        replaceStool(id, passed, stools)
        updateEndTime(id, endTime)
    }

    @Query("DELETE FROM walks WHERE id = :id")
    suspend fun deleteWalk(id: Long)
}
