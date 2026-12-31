package com.quienesmasprobable.app

import com.quienesmasprobable.app.data.DeckId
import com.quienesmasprobable.app.data.PromptCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptCatalogTest {

    @Test
    fun everyDeckHasAtLeast120Prompts() {
        DeckId.entries.forEach { deck ->
            val count = PromptCatalog.promptsFor(deck).size
            assertTrue("Deck ${deck.name} has only $count prompts", count >= 120)
        }
        assertTrue(PromptCatalog.promptsFor(DeckId.PICANTE).size >= 180)
    }

    @Test
    fun allPromptIdsAreUnique() {
        val ids = PromptCatalog.allBuiltInPrompts.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun allPromptTextsAreNonBlankAndUnique() {
        val texts = PromptCatalog.allBuiltInPrompts.map { it.text.trim().lowercase() }
        assertTrue(texts.all { it.length >= 10 })
        assertEquals(texts.size, texts.toSet().size)
    }
}
