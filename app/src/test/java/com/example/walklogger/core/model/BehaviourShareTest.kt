package com.example.walklogger.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BehaviourShareTest {

    private val pulling = BehaviourIssue(id = 1, name = "Pulling")
    private val barking = BehaviourIssue(id = 2, name = "Barking")
    private val lunging = BehaviourIssue(id = 3, name = "Lunging")

    private fun walk(vararg issues: BehaviourIssue) = Walk(
        id = 1,
        dogId = 1,
        handlers = listOf("Anna"),
        startTime = 0,
        endTime = 1,
        behaviourIssues = issues.toList(),
    )

    @Test
    fun `each share is held against all the walks, also for an issue these walks lack`() {
        val these = listOf(walk(barking), walk(barking, pulling))
        val all = these + listOf(walk(pulling), walk(lunging))
        assertEquals(
            listOf(
                BehaviourShare(barking, walkCount = 2, share = 1f, shareOfAll = 0.5f),
                BehaviourShare(pulling, walkCount = 1, share = 0.5f, shareOfAll = 0.5f),
                BehaviourShare(lunging, walkCount = 0, share = 0f, shareOfAll = 0.25f),
            ),
            these.behaviourShares(all, limit = 5),
        )
    }

    @Test
    fun `the limit keeps the most common and a tie goes to the one more common overall`() {
        val these = listOf(walk(pulling, barking, lunging), walk(pulling))
        val all = these + walk(lunging)
        assertEquals(
            listOf(pulling, lunging),
            these.behaviourShares(all, limit = 2).map { it.issue },
        )
    }

    @Test
    fun `an excluded issue leaves its place to the next one`() {
        val walks = listOf(walk(pulling, barking), walk(pulling))
        assertEquals(
            listOf(barking),
            walks.behaviourShares(walks, limit = 1, excluding = pulling).map { it.issue },
        )
    }
}
