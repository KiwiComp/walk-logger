package com.example.walklogger.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StoolEditsTest {

    private val no = StoolAnswer(emptyList())
    private val firm = Stool(textures = listOf(StoolTexture.FIRM))
    private val soft = Stool(textures = listOf(StoolTexture.SOFT))

    @Test
    fun `yes starts with one undescribed stool`() {
        assertEquals(StoolAnswer(listOf(Stool())), null.withPassed(true))
        assertEquals(StoolAnswer(listOf(Stool())), no.withPassed(true))
    }

    @Test
    fun `yes again keeps the stools and no drops them`() {
        val answer = StoolAnswer(listOf(firm, soft))
        assertEquals(answer, answer.withPassed(true))
        assertEquals(no, answer.withPassed(false))
    }

    @Test
    fun `an edit only changes the stool at its index`() {
        val answer = StoolAnswer(listOf(firm)).addStool()
            .updateStoolAt(1) { it.copy(quantity = StoolQuantity.SMALL_NORMAL) }
        assertEquals(
            StoolAnswer(listOf(firm, Stool(quantity = StoolQuantity.SMALL_NORMAL))),
            answer,
        )
    }

    @Test
    fun `removing the last stool leaves the question unanswered`() {
        val one = StoolAnswer(listOf(firm, soft)).removeStool(0)
        assertEquals(StoolAnswer(listOf(soft)), one)
        assertNull(one?.removeStool(0))
    }

    @Test
    fun `toggling adds in a fixed order and removes again`() {
        val both = soft.toggleTexture(StoolTexture.FIRM)
        assertEquals(listOf(StoolTexture.FIRM, StoolTexture.SOFT), both.textures)
        assertEquals(soft, both.toggleTexture(StoolTexture.FIRM))
    }
}
