package com.samir.galxplay

import com.samir.galxplay.data.AniListMangaEnricher
import com.samir.galxplay.data.MangaHistoryEntry
import com.samir.galxplay.data.MangaLibraryState
import com.samir.galxplay.data.MangaLibraryStore
import com.samir.galxplay.ui.manga.filterMangaContinueReading
import com.samir.galxplay.ui.manga.isMangaEntryNsfw
import com.samir.galxplay.ui.manga.needsAmbientMangaFrame
import com.samir.galxplay.ui.manga.resolveMangaDetailTags
import com.samir.galxplay.ui.manga.snapMangaGridAspectRatio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Milestone5MangaPolishTest {

    @Test
    fun decodesHtmlEntitiesAndParsesAniListGenres() {
        val decoded = AniListMangaEnricher.decodeHtmlEntities(
            "Gol D. Roger, referred to as the &#34;Pirate King,&#34; &amp; his crew&#39;s legacy.<br>Next line."
        )
        assertEquals("Gol D. Roger, referred to as the \"Pirate King,\" & his crew's legacy.\nNext line.", decoded)

        val sample = """
            {
              "data": {
                "Media": {
                  "title": { "english": "One Piece", "romaji": "ONE PIECE" },
                  "averageScore": 91,
                  "status": "RELEASING",
                  "chapters": null,
                  "volumes": 108,
                  "genres": ["Action", "Adventure", "Comedy", "Fantasy"],
                  "description": "The &#34;Pirate King&#34; awaits.",
                  "recommendations": { "nodes": [] }
                }
              }
            }
        """.trimIndent()

        val parsed = AniListMangaEnricher.parseResponse(sample)
        assertNotNull(parsed)
        assertEquals("The \"Pirate King\" awaits.", parsed!!.description)
        assertEquals(listOf("Action", "Adventure", "Comedy", "Fantasy"), parsed.genres)
    }

    @Test
    fun usesAmbientFrameOnlyForSquareAndWidePosters() {
        assertFalse(needsAmbientMangaFrame(0.65f))
        assertFalse(needsAmbientMangaFrame(0.78f))
        assertTrue(needsAmbientMangaFrame(0.95f))
        assertTrue(needsAmbientMangaFrame(1.42f))
        assertEquals(0.68f, snapMangaGridAspectRatio(0.65f), 0.001f)
    }

    @Test
    fun isolatesContinueReadingAndRespectsDefaultOffAdultHistory() {
        assertFalse(MangaLibraryState().saveAdultHistory)
        assertTrue(MangaLibraryStore.shouldRecordProgress(isEntryNsfw = false, saveAdultHistory = false))
        assertFalse(MangaLibraryStore.shouldRecordProgress(isEntryNsfw = true, saveAdultHistory = false))
        assertTrue(MangaLibraryStore.shouldRecordProgress(isEntryNsfw = true, saveAdultHistory = true))

        val sfwItem = MangaHistoryEntry(
            key = "mangafreak|1", providerId = "mangafreak", mangaTitle = "One Piece",
            mangaUrl = "https://example.com/1", posterUrl = "", chapterId = "c1",
            chapterTitle = "Ch 1", chapterUrl = "https://example.com/1/c1", isNsfw = false
        )
        val legacyUntaggedNsfwItem = MangaHistoryEntry(
            key = "hentaiera|2", providerId = "hentaiera", mangaTitle = "Gallery",
            mangaUrl = "https://example.com/2", posterUrl = "", chapterId = "c1",
            chapterTitle = "Full", chapterUrl = "https://example.com/2/c1", isNsfw = false
        )
        val nsfwIds = setOf("hentaiera", "hentaifox")
        assertTrue(isMangaEntryNsfw(legacyUntaggedNsfwItem.isNsfw, legacyUntaggedNsfwItem.providerId, nsfwIds))

        val all = listOf(legacyUntaggedNsfwItem, sfwItem)

        // SFW source never shows legacy 18+ even if saveAdultHistory is ON
        assertEquals(
            listOf(sfwItem),
            filterMangaContinueReading(all, isAdultUnlocked = true, activeProviderIsNsfw = false, saveAdultHistory = true, nsfwProviderIds = nsfwIds)
        )

        // 18+ source with saveAdultHistory OFF (default) hides 18+ continue reading
        assertTrue(
            filterMangaContinueReading(all, isAdultUnlocked = true, activeProviderIsNsfw = true, saveAdultHistory = false, nsfwProviderIds = nsfwIds).isEmpty()
        )

        // 18+ source with saveAdultHistory ON shows 18+ continue reading
        assertEquals(
            listOf(legacyUntaggedNsfwItem),
            filterMangaContinueReading(all, isAdultUnlocked = true, activeProviderIsNsfw = true, saveAdultHistory = true, nsfwProviderIds = nsfwIds)
        )
    }

    @Test
    fun resolvesRichDetailTagsForBothSfwAndNonAniList18Plus() {
        val sfwTags = resolveMangaDetailTags(
            providerGenres = listOf("Action", "Fantasy"),
            aniListGenres = listOf("fantasy", "Adventure"),
            qualityTag = "MANGA",
            title = "One Piece",
            synopsis = "Pirate story",
            chapterCount = 1100,
            isNsfw = false
        )
        assertEquals(listOf("Action", "Fantasy", "Adventure"), sfwTags)

        val fallbackTags = resolveMangaDetailTags(
            providerGenres = emptyList(),
            aniListGenres = emptyList(),
            qualityTag = "MANGA",
            title = "[Artist] Sample Title",
            synopsis = "Full Japanese Manga / Doujinshi (91 pages)",
            chapterCount = 1,
            isNsfw = true
        )
        assertTrue(fallbackTags.contains("Manga"))
        assertTrue(fallbackTags.contains("Doujinshi"))
        assertTrue(fallbackTags.contains("Japanese"))
        assertTrue(fallbackTags.contains("One-Shot"))
        assertTrue(fallbackTags.contains("18+ Vault"))
        assertFalse(fallbackTags.isEmpty())
    }
}
