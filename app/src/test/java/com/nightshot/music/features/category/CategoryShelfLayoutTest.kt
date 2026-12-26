package com.nightshot.music.features.category

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CategoryShelfLayoutTest {
    @Test fun emptyServerGroupsUseFallbackWhilePopulatedGroupsKeepContentAndOrder() {
        val blank = com.nightshot.music.core.music.HomeSection("Empty", emptyList())
        val real = com.nightshot.music.core.music.HomeSection(
            "Popular",
            listOf(com.nightshot.music.core.music.SearchResult(
                videoId = "test", title = "Song", uploader = "Artist", thumbnailUrl = ""
            ))
        )
        assertEquals(emptyList<com.nightshot.music.core.music.HomeSection>(), categoryDisplayableShelves(listOf(blank)))
        assertEquals(listOf(real, real), categoryDisplayableShelves(listOf(blank, real, blank, real)))
    }

    @Test fun shelvesWithTheSameServerTitleHaveDistinctKeys() {
        assertNotEquals(categoryShelfKey(0, "Popular"), categoryShelfKey(1, "Popular"))
        assertNotEquals(categoryShelfKey(2, ""), categoryShelfKey(3, ""))
    }

    @Test fun loadingSlotCountStaysBoundedAtUnusualViewportWidths() {
        assertEquals(1, categoryPlaceholderSlots(14f, 16f, 166f))
        assertEquals(3, categoryPlaceholderSlots(395f, 16f, 166f))
        assertEquals(16, categoryPlaceholderSlots(9000f, 16f, 166f))
        assertEquals(3, categoryPlaceholderSlots(Float.POSITIVE_INFINITY, 16f, 166f))
        assertEquals(3, categoryPlaceholderSlots(395f, 16f, 0f))
    }
}
