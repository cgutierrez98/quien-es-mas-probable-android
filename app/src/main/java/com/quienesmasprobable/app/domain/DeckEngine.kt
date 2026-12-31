package com.quienesmasprobable.app.domain

import com.quienesmasprobable.app.data.DeckId
import com.quienesmasprobable.app.data.PromptCard
import kotlin.random.Random

/**
 * Pure game engine managing a shuffled card session without repeats,
 * undo history, and progress tracking.
 */
class DeckEngine(
    private val random: Random = Random.Default
) {
    private var pool: List<PromptCard> = emptyList()
    private var queue: MutableList<PromptCard> = mutableListOf()
    private var history: MutableList<PromptCard> = mutableListOf()
    private var seenIds: MutableSet<String> = mutableSetOf()
    private var current: PromptCard? = null

    val currentCard: PromptCard? get() = current
    val totalCount: Int get() = pool.size
    val seenCount: Int get() = seenIds.size
    val canGoBack: Boolean get() = history.isNotEmpty()
    val isCompleted: Boolean get() = pool.isNotEmpty() && current == null && queue.isEmpty()

    fun start(
        cards: List<PromptCard>,
        alreadySeenIds: Set<String> = emptySet(),
        shuffle: Boolean = true
    ) {
        pool = cards
        history.clear()
        seenIds = alreadySeenIds.intersect(cards.map { it.id }.toSet()).toMutableSet()

        val unseen = cards.filterNot { it.id in seenIds }.toMutableList()
        if (shuffle) {
            unseen.shuffle(random)
        }
        queue = unseen

        current = if (queue.isNotEmpty()) {
            val first = queue.removeAt(0)
            seenIds.add(first.id)
            first
        } else {
            null
        }
    }

    fun upcoming(count: Int = 2): List<PromptCard> = queue.take(count)

    fun next(): PromptCard? {
        current?.let { history.add(it) }
        current = if (queue.isNotEmpty()) {
            val nextCard = queue.removeAt(0)
            seenIds.add(nextCard.id)
            nextCard
        } else {
            null
        }
        return current
    }

    fun previous(): PromptCard? {
        if (history.isEmpty()) return current
        current?.let { queue.add(0, it) }
        current = history.removeAt(history.lastIndex)
        return current
    }

    fun resetAndReshuffle() {
        seenIds.clear()
        history.clear()
        val fresh = pool.toMutableList()
        fresh.shuffle(random)
        queue = fresh
        current = if (queue.isNotEmpty()) {
            val first = queue.removeAt(0)
            seenIds.add(first.id)
            first
        } else {
            null
        }
    }

    fun seenIdsFor(deckId: DeckId): Set<String> {
        val deckCardIds = pool.filter { it.deckId == deckId }.map { it.id }.toSet()
        return seenIds.intersect(deckCardIds)
    }

    fun currentSeenIds(): Set<String> = seenIds.toSet()

    fun updateCardTextOrRemove(updatedCards: List<PromptCard>) {
        val mapById = updatedCards.associateBy { it.id }
        pool = pool.mapNotNull { mapById[it.id] }
        queue = queue.mapNotNull { mapById[it.id] }.toMutableList()
        history = history.mapNotNull { mapById[it.id] }.toMutableList()
        seenIds = seenIds.intersect(mapById.keys).toMutableSet()
        current = current?.let { mapById[it.id] }
        if (current == null && queue.isNotEmpty()) {
            val first = queue.removeAt(0)
            seenIds.add(first.id)
            current = first
        }
    }
}
