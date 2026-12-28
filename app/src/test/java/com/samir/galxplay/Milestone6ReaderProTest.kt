package com.samir.galxplay

import com.samir.galxplay.data.MangaLibraryState
import com.samir.galxplay.data.MangaLibraryStore
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.ui.manga.buildMangaColorMatrixValues
import com.samir.galxplay.ui.manga.extractChapterNumber
import com.samir.galxplay.ui.manga.isChaptersAscendingOrder
import com.samir.galxplay.ui.manga.resolveMangaPosterReferer
import com.samir.galxplay.ui.manga.resolveWebtoonPageIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Milestone6ReaderProTest {

    @Test
    fun detectsChapterOrderEvenWhenProviderLeavesEpisodeNumbersZero() {
        val newestFirst = listOf(
            Episode(id = "a", season = 1, number = 0, title = "Chapter 12.5", url = "/12-5"),
            Episode(id = "b", season = 1, number = 0, title = "Chapter 2", url = "/2"),
            Episode(id = "c", season = 1, number = 0, title = "Chapter 1", url = "/1")
        )
        assertEquals(12.5, extractChapterNumber(newestFirst[0])!!, 0.001)
        assertFalse(isChaptersAscendingOrder(newestFirst))

        val oldestFirst = newestFirst.reversed()
        assertTrue(isChaptersAscendingOrder(oldestFirst))
    }

    @Test
    fun resolvesWebtoonBottomPageAccurately() {
        // When footer card is visible or canScrollForward is false, must report last page (128/128 -> idx 127)
        assertEquals(
            127,
            resolveWebtoonPageIndex(
                firstVisibleIndex = 125,
                midpointItemIndex = 126,
                footerVisible = true,
                canScrollForward = false,
                totalPages = 128
            )
        )
        // Normal mid-chapter scrolling uses midpoint page
        assertEquals(
            14,
            resolveWebtoonPageIndex(
                firstVisibleIndex = 13,
                midpointItemIndex = 14,
                footerVisible = false,
                canScrollForward = true,
                totalPages = 128
            )
        )
    }

    @Test
    fun buildsZeroLagGpuEnhanceAndSoftPaperMatrices() {
        assertNull(buildMangaColorMatrixValues("original", softPaper = false))

        val softPaperOnly = buildMangaColorMatrixValues("original", softPaper = true)
        assertNotNull(softPaperOnly)
        assertEquals(20, softPaperOnly!!.size)
        assertTrue(softPaperOnly[0] > softPaperOnly[12]) // warmer red than blue

        val crispInk = buildMangaColorMatrixValues("crisp_ink", softPaper = false)
        assertNotNull(crispInk)
        assertTrue(crispInk!![0] > 1.15f)
        assertTrue(crispInk[4] < 0f)

        assertEquals("original", MangaLibraryStore.normalizeEnhancePreset("unknown"))
        assertEquals("vivid", MangaLibraryStore.normalizeEnhancePreset("VIVID"))
    }

    @Test
    fun v3LibraryStateDefaultsAreSafe() {
        val state = MangaLibraryState()
        assertEquals(3, state.schemaVersion)
        assertTrue(state.seamlessChapters)
        assertTrue(state.immersiveFullscreen)
        assertEquals("original", state.enhancePreset)
        assertFalse(state.softPaperMode)
        assertFalse(state.saveAdultHistory)
    }

    @Test
    fun resolvesMangaKatanaAndExistingPosterReferers() {
        assertEquals(
            "https://mangakatana.com/",
            resolveMangaPosterReferer("https://mangakatana.com/imgs/cover/09c/25/c0ede.jpg")
        )
        assertEquals(
            "https://weebcentral.com/",
            resolveMangaPosterReferer("https://temp.compsci88.com/cover/sample.jpg")
        )
        assertNull(resolveMangaPosterReferer("https://mangadot.net/uploads/sample.webp"))
    }
}
