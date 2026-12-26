package com.samir.galxplay

import com.samir.galxplay.data.AniListMangaEnricher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class AniListMangaEnricherTest {

    @Test
    fun parsesAniListMediaAndRecommendations() {
        val sample = """
            {
              "data": {
                "Media": {
                  "title": { "english": "Witch Hat Atelier", "romaji": "Tongari Boushi no Atelier" },
                  "averageScore": 86,
                  "status": "RELEASING",
                  "chapters": null,
                  "volumes": 13,
                  "description": "<b>Coco</b> dreams of magic.",
                  "recommendations": {
                    "nodes": [
                      {
                        "mediaRecommendation": {
                          "title": { "english": "Frieren", "romaji": "Sousou no Frieren" },
                          "coverImage": { "large": "https://s4.anilist.co/frieren.jpg" },
                          "averageScore": 89
                        }
                      }
                    ]
                  }
                }
              }
            }
        """.trimIndent()

        val parsed = AniListMangaEnricher.parseResponse(sample)
        assertNotNull(parsed)
        assertEquals("Witch Hat Atelier", parsed!!.title)
        assertEquals("8.6", parsed.scoreOutOfTen)
        assertEquals("Releasing", parsed.status)
        assertEquals(13, parsed.volumes)
        assertEquals("Coco dreams of magic.", parsed.description)
        assertEquals(1, parsed.recommendations.size)
        assertEquals("Frieren", parsed.recommendations[0].title)
        assertEquals("8.9", parsed.recommendations[0].scoreOutOfTen)
    }
}
