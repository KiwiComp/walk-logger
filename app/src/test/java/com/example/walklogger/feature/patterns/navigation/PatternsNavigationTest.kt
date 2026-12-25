package com.example.walklogger.feature.patterns.navigation

import androidx.navigation3.runtime.NavKey
import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.feature.walkdetail.navigation.closeWalkDetail
import com.example.walklogger.feature.walkdetail.navigation.navigateToWalkDetail
import org.junit.Assert.assertEquals
import org.junit.Test

class PatternsNavigationTest {

    private val pulling = WalkCriterion.WithBehaviour(BehaviourIssue(id = 1, name = "Pulling"))
    private val walks = PatternWalksDestination(WalkFilter(), pulling)
    private val backStack = mutableListOf<NavKey>(PatternsDestination)

    @Test
    fun `tapping back twice on a walk stops at the list it was opened from`() {
        backStack.navigateToPatternWalks(WalkFilter(), pulling)
        backStack.navigateToWalkDetail(walkId = 7)

        backStack.closeWalkDetail()
        backStack.closeWalkDetail()

        assertEquals(listOf(PatternsDestination, walks), backStack)
    }

    @Test
    fun `tapping back twice on the list stops at patterns`() {
        backStack.navigateToPatternWalks(WalkFilter(), pulling)

        backStack.closePatternWalks()
        backStack.closePatternWalks()

        assertEquals(listOf(PatternsDestination), backStack)
    }

    @Test
    fun `a walk opened by a double tap closes in one go`() {
        backStack.navigateToWalkDetail(walkId = 7)
        backStack.navigateToWalkDetail(walkId = 7)

        backStack.closeWalkDetail()

        assertEquals(listOf(PatternsDestination), backStack)
    }
}
