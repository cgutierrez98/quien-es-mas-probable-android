package com.quienesmasprobable.app

import com.quienesmasprobable.app.data.DeckId
import com.quienesmasprobable.app.data.PromptCard
import com.quienesmasprobable.app.domain.DeckEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DeckEngineTest {

    private fun sampleCards(count: Int, deckId: DeckId = DeckId.CLASICO): List<PromptCard> =
        (1..count).map { PromptCard(id = "${deckId.name}_$it", deckId = deckId, text = "frase $it.") }

    @Test
    fun startSelectsFirstCardAndTracksProgress() {
        val engine = DeckEngine(Random(42))
        val cards = sampleCards(5)
        engine.start(cards)

        assertNotNull(engine.currentCard)
        assertEquals(5, engine.totalCount)
        assertEquals(1, engine.seenCount)
        assertFalse(engine.canGoBack)
        assertFalse(engine.isCompleted)
    }

    @Test
    fun iteratingThroughDeckNeverRepeatsAndCompletes() {
        val engine = DeckEngine(Random(123))
        val cards = sampleCards(10)
        engine.start(cards)

        val visited = mutableSetOf<String>()
        while (engine.currentCard != null) {
            val id = engine.currentCard!!.id
            assertTrue("Duplicate card id $id", visited.add(id))
            engine.next()
        }

        assertEquals(10, visited.size)
        assertTrue(engine.isCompleted)
        assertNull(engine.currentCard)
    }

    @Test
    fun previousRestoresLastCardAndAllowsAdvancingAgain() {
        val engine = DeckEngine(Random(7))
        engine.start(sampleCards(4), shuffle = false)

        val first = engine.currentCard
        val second = engine.next()
        assertNotNull(second)
        assertTrue(engine.canGoBack)

        val back = engine.previous()
        assertEquals(first?.id, back?.id)
        val forwardAgain = engine.next()
        assertEquals(second?.id, forwardAgain?.id)
    }

    @Test
    fun startSkipsAlreadySeenIds() {
        val engine = DeckEngine(Random(99))
        val cards = sampleCards(5)
        val seen = setOf(cards[0].id, cards[1].id, cards[2].id)
        engine.start(cards, alreadySeenIds = seen)

        assertEquals(4, engine.seenCount)
        val remaining = mutableSetOf<String>()
        while (engine.currentCard != null) {
            remaining.add(engine.currentCard!!.id)
            engine.next()
        }
        assertEquals(setOf(cards[3].id, cards[4].id), remaining)
    }

    @Test
    fun resetAndReshuffleClearsProgressAndRestarts() {
        val engine = DeckEngine(Random(5))
        engine.start(sampleCards(3))
        engine.next()
        engine.next()
        engine.next()
        assertTrue(engine.isCompleted)

        engine.resetAndReshuffle()
        assertFalse(engine.isCompleted)
        assertNotNull(engine.currentCard)
        assertEquals(1, engine.seenCount)
        assertFalse(engine.canGoBack)
    }

    @Test
    fun mixTracksSeenIdsPerDeckIndependently() {
        val engine = DeckEngine(Random(11))
        val mixed = sampleCards(2, DeckId.CLASICO) + sampleCards(2, DeckId.FIESTA)
        engine.start(mixed, shuffle = false)

        assertEquals(1, engine.seenIdsFor(DeckId.CLASICO).size)
        assertEquals(0, engine.seenIdsFor(DeckId.FIESTA).size)
        engine.next()
        engine.next()
        assertEquals(2, engine.seenIdsFor(DeckId.CLASICO).size)
        assertEquals(1, engine.seenIdsFor(DeckId.FIESTA).size)
    }
}
