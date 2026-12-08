package com.example

import com.example.game.UnoEngine
import com.example.model.CardValue
import com.example.model.ElementColor
import com.example.model.UnoCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class UnoEngineTest {

    @Test
    fun deckHasStandard108Cards() {
        val deck = UnoEngine.createShuffledDeck(Random(42))
        assertEquals(108, deck.size)
        assertEquals(4, deck.count { it.value == CardValue.WILD })
        assertEquals(4, deck.count { it.value == CardValue.WILD_DRAW_FOUR })
    }

    @Test
    fun cardMatchingFollowsElementOrSymbolOrWild() {
        val top = UnoCard(1, ElementColor.FIRE, CardValue.FIVE)
        assertTrue(UnoCard(2, ElementColor.FIRE, CardValue.TWO).canPlayOn(top, ElementColor.FIRE))
        assertTrue(UnoCard(3, ElementColor.WATER, CardValue.FIVE).canPlayOn(top, ElementColor.FIRE))
        assertTrue(UnoCard(4, ElementColor.WILD, CardValue.WILD).canPlayOn(top, ElementColor.FIRE))
        assertFalse(UnoCard(5, ElementColor.WATER, CardValue.TWO).canPlayOn(top, ElementColor.FIRE))
    }

    @Test
    fun nextPlayerIndexWrapsInBothDirections() {
        assertEquals(1, UnoEngine.nextPlayerIndex(0, 1, 4, 1))
        assertEquals(3, UnoEngine.nextPlayerIndex(0, -1, 4, 1))
        assertEquals(0, UnoEngine.nextPlayerIndex(2, 1, 4, 2))
    }
}
