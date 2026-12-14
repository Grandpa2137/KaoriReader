package app.kaori.reader.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The glossary cache key is what tells the translation cache whether a stored translation
 * is still valid: change a term and the old translation must not be served again.
 */
class GlossaryTest {

    @Test
    fun `same glossary gives the same key`() {
        val a = listOf(GlossaryEntry("Kuro", "Kuro"), GlossaryEntry("young master", "young lord"))
        val b = listOf(GlossaryEntry("Kuro", "Kuro"), GlossaryEntry("young master", "young lord"))
        assertEquals(GlossaryStore.cacheKey(a), GlossaryStore.cacheKey(b))
    }

    @Test
    fun `key does not depend on entry order`() {
        val a = listOf(GlossaryEntry("Kuro", "Kuro"), GlossaryEntry("Aria", "Aria"))
        val b = listOf(GlossaryEntry("Aria", "Aria"), GlossaryEntry("Kuro", "Kuro"))
        assertEquals(GlossaryStore.cacheKey(a), GlossaryStore.cacheKey(b))
    }

    @Test
    fun `changing a translation changes the key`() {
        val a = listOf(GlossaryEntry("young master", "young lord"))
        val b = listOf(GlossaryEntry("young master", "young master"))
        assertNotEquals(GlossaryStore.cacheKey(a), GlossaryStore.cacheKey(b))
    }

    @Test
    fun `key ignores case and surrounding spaces`() {
        val a = listOf(GlossaryEntry("Kuro", "Kuro"))
        val b = listOf(GlossaryEntry(" kuro ", "KURO"))
        assertEquals(GlossaryStore.cacheKey(a), GlossaryStore.cacheKey(b))
    }

    @Test
    fun `empty glossary still has a versioned key`() {
        assertTrue(GlossaryStore.cacheKey(emptyList()).startsWith("t"))
        assertEquals(GlossaryStore.cacheKey(emptyList()), GlossaryStore.cacheKey(emptyList()))
    }
}
