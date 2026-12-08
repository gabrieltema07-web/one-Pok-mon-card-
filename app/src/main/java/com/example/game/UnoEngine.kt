package com.example.game

import com.example.model.CardValue
import com.example.model.ElementColor
import com.example.model.UnoCard
import kotlin.random.Random

object UnoEngine {

    fun createShuffledDeck(random: Random = Random.Default): List<UnoCard> {
        val cards = mutableListOf<UnoCard>()
        var nextId = 1

        for (color in ElementColor.standardElements) {
            cards.add(UnoCard(nextId++, color, CardValue.ZERO))
            val numbered = listOf(
                CardValue.ONE, CardValue.TWO, CardValue.THREE, CardValue.FOUR,
                CardValue.FIVE, CardValue.SIX, CardValue.SEVEN, CardValue.EIGHT, CardValue.NINE
            )
            for (value in numbered) {
                cards.add(UnoCard(nextId++, color, value))
                cards.add(UnoCard(nextId++, color, value))
            }
            val actions = listOf(CardValue.SKIP, CardValue.REVERSE, CardValue.DRAW_TWO)
            for (action in actions) {
                cards.add(UnoCard(nextId++, color, action))
                cards.add(UnoCard(nextId++, color, action))
            }
        }

        repeat(4) {
            cards.add(UnoCard(nextId++, ElementColor.WILD, CardValue.WILD))
            cards.add(UnoCard(nextId++, ElementColor.WILD, CardValue.WILD_DRAW_FOUR))
        }

        return cards.shuffled(random)
    }

    fun replenishDrawPile(
        currentDrawPile: List<UnoCard>,
        discardPile: List<UnoCard>,
        needed: Int,
        random: Random = Random.Default
    ): Pair<List<UnoCard>, List<UnoCard>> {
        if (currentDrawPile.size >= needed || discardPile.size <= 1) {
            return currentDrawPile to discardPile
        }
        val topCard = discardPile.last()
        val recyclable = discardPile.dropLast(1).shuffled(random)
        return (currentDrawPile + recyclable) to listOf(topCard)
    }

    fun nextPlayerIndex(current: Int, direction: Int, playerCount: Int, steps: Int = 1): Int {
        if (playerCount <= 0) return 0
        val raw = (current + direction * steps) % playerCount
        return if (raw < 0) raw + playerCount else raw
    }

    fun chooseBestAiCard(
        hand: List<UnoCard>,
        topCard: UnoCard,
        activeColor: ElementColor,
        nextPlayerCardCount: Int
    ): UnoCard? {
        val playable = hand.filter { it.canPlayOn(topCard, activeColor) }
        if (playable.isEmpty()) return null

        // If next player is close to winning, prioritize aggressive action cards
        if (nextPlayerCardCount <= 2) {
            playable.firstOrNull { it.value == CardValue.WILD_DRAW_FOUR }?.let { return it }
            playable.firstOrNull { it.value == CardValue.DRAW_TWO }?.let { return it }
            playable.firstOrNull { it.value == CardValue.SKIP }?.let { return it }
            playable.firstOrNull { it.value == CardValue.REVERSE }?.let { return it }
        }

        // Prefer non-wild cards first to save wilds for emergencies
        val nonWild = playable.filter { !it.value.isWild }
        if (nonWild.isNotEmpty()) {
            // Prefer action cards moderately, or matching color cards with highest numeric symbol
            return nonWild.maxByOrNull { card ->
                val colorBonus = if (card.color == activeColor) 10 else 0
                val actionBonus = if (card.value.isAction) 5 else card.value.ordinal
                colorBonus + actionBonus
            }
        }

        return playable.firstOrNull { it.value == CardValue.WILD } ?: playable.first()
    }

    fun chooseBestAiColor(hand: List<UnoCard>, preferredElement: ElementColor?): ElementColor {
        val counts = ElementColor.standardElements.associateWith { elem ->
            hand.count { it.color == elem }
        }
        val best = counts.maxByOrNull { it.value }
        if (best != null && best.value > 0) return best.key
        return preferredElement?.takeIf { it != ElementColor.WILD } ?: ElementColor.FIRE
    }
}
