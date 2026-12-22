package com.samir.galxplay

import com.samir.galxplay.ui.components.isDualCoverPosterUrl
import com.samir.galxplay.ui.components.shouldFocusRightCover
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PosterCoverAlignmentTest {

    @Test
    fun focusesRightHalfForWideDualSidedCovers() {
        val regular = "https://d.surrit.com/sone-614/cover-n.jpg"
        val uncensored = "https://d.surrit.com/midv-361-uncensored-leak/cover-n.jpg"

        assertTrue(isDualCoverPosterUrl(regular))
        assertTrue(shouldFocusRightCover(regular, 800, 600))
        assertTrue(shouldFocusRightCover(uncensored, 800, 538))
    }

    @Test
    fun keepsCenterForSquareFc2AndStandardMoviePosters() {
        val fc2 = "https://d.surrit.com/fc2-ppv-5026155/cover-n.jpg"
        val moviebox = "https://pbcdnw.aoneroom.com/image/2025/11/11/sample.jpeg"

        assertFalse(shouldFocusRightCover(fc2, 0, 0))
        assertFalse(shouldFocusRightCover(fc2, 800, 800))
        assertFalse(isDualCoverPosterUrl(moviebox))
        assertFalse(shouldFocusRightCover(moviebox, 800, 600))
    }
}
