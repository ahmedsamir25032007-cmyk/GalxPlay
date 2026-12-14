package com.samir.galxplay

import com.samir.galxplay.data.SavedMediaStore
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SavedMediaStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun sampleItem(id: String, providerId: String, title: String) = MediaItem(
        id = id,
        title = title,
        url = "https://example.com/watch/$id",
        posterUrl = "https://example.com/img/$id.jpg",
        backdropUrl = "https://example.com/bg/$id.jpg",
        type = MediaType.SERIES,
        year = "2026",
        quality = "1080P",
        languages = listOf("HI", "EN"),
        genres = listOf("Sci-Fi", "Thriller"),
        rating = "8.7",
        synopsis = "Sample saved item",
        providerId = providerId
    )

    @Test
    fun persistsSavedItemsAcrossStoreInstances() {
        val file = File(tempFolder.newFolder("saved"), "saved.json")
        val item = sampleItem("m1", "alpha", "Dark Horizon")

        val storeA = SavedMediaStore(file)
        assertTrue(storeA.toggle(item))
        assertTrue(storeA.isSaved(item))

        val storeB = SavedMediaStore(file)
        val loaded = storeB.listSaved()
        assertEquals(1, loaded.size)
        assertEquals("Dark Horizon", loaded[0].title)
        assertEquals(MediaType.SERIES, loaded[0].type)
        assertEquals(listOf("HI", "EN"), loaded[0].languages)
    }

    @Test
    fun isolatesItemsWithSameIdAcrossDifferentProviders() {
        val file = File(tempFolder.newFolder("saved2"), "saved.json")
        val a = sampleItem("101", "provider-a", "Movie A")
        val b = sampleItem("101", "provider-b", "Movie B")

        val store = SavedMediaStore(file)
        assertTrue(store.toggle(a))
        assertTrue(store.toggle(b))
        assertEquals(2, store.listSaved().size)

        assertFalse(store.toggle(a))
        assertFalse(store.isSaved(a))
        assertTrue(store.isSaved(b))
        assertEquals(1, store.listSaved().size)
    }
}
