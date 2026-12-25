package com.example.walklogger.feature.patterns.component

import org.junit.Assert.assertEquals
import org.junit.Test

class RatingLabelTest {

    @Test
    fun `the change agrees with the two ratings as they are shown`() {
        assertEquals(0.1, shownRatingChange(rating = 4.26, other = 4.24), 0.0)
        assertEquals(0.0, shownRatingChange(rating = 4.34, other = 4.26), 0.0)
    }
}
