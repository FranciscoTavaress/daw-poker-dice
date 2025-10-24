package pt.isel.daw.pokerdice

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pt.isel.daw.pokerdice.domain.game.Dice
import pt.isel.daw.pokerdice.domain.game.Face
import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.repository.memory.MemPlayerHandsRepository
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MemPlayerHandsRepositoryTest {
    private lateinit var repo: MemPlayerHandsRepository
    private lateinit var hands: MutableList<PlayerHand>

    @BeforeEach
    fun setup() {
        hands = mutableListOf()
        repo = MemPlayerHandsRepository(hands)
    }

    // helper para criar uma mão válida com 5 dados fixos
    private fun handOf(vararg faces: Face): Hand = Hand(faces.map { Dice(it) })

    @Test
    fun `insertInitialRoll adds PlayerHand with numTry 1`() {
        val hand = handOf(Face.ACE, Face.KING, Face.QUEEN, Face.JACK, Face.TEN)
        repo.insertInitialRoll(roundId = 1, playerId = 10, newHand = hand)

        assertEquals(1, hands.size)
        val stored = hands.first()
        assertEquals(1, stored.numTry)
        assertEquals(hand, stored.hand)
        assertNull(stored.holdMask)
    }

    @Test
    fun `insertReroll adds PlayerHand with incremented numTry`() {
        val hand1 = handOf(Face.ACE, Face.ACE, Face.ACE, Face.ACE, Face.ACE)
        val hand2 = handOf(Face.NINE, Face.NINE, Face.NINE, Face.NINE, Face.NINE)

        repo.insertInitialRoll(1, 5, hand1)
        repo.insertReroll(1, 5, 2, hand2)

        assertEquals(2, hands.size)
        val reroll = hands.last()
        assertEquals(2, reroll.numTry)
        assertEquals(hand2, reroll.hand)
        assertNull(reroll.holdMask)
    }

    @Test
    fun `getLastHand returns hand with highest numTry`() {
        repo.insertInitialRoll(1, 7, handOf(Face.ACE, Face.ACE, Face.ACE, Face.ACE, Face.ACE))
        repo.insertReroll(1, 7, 2, handOf(Face.KING, Face.KING, Face.KING, Face.KING, Face.KING))
        val last = repo.getLastHand(1, 7)

        assertNotNull(last)
        assertEquals(2, last.numTry)
        assertEquals(handOf(Face.KING, Face.KING, Face.KING, Face.KING, Face.KING), last.hand)
    }

    @Test
    fun `finalizeCurrentHand sets holdMask to 31`() {
        repo.insertInitialRoll(1, 8, handOf(Face.JACK, Face.JACK, Face.JACK, Face.JACK, Face.JACK))
        repo.finalizeCurrentHand(1, 8)

        val finalized = hands.first()
        assertEquals(31, finalized.holdMask)
    }

    @Test
    fun `updateHoldMaskOfLastPlay updates holdMask correctly`() {
        repo.insertInitialRoll(2, 20, handOf(Face.TEN, Face.TEN, Face.TEN, Face.TEN, Face.TEN))
        repo.updateHoldMaskOfLastPlay(2, 20, numTry = 1, holdMask = 18)

        val updated = hands.first()
        assertEquals(18, updated.holdMask)
    }

    @Test
    fun `getFinalHands returns only finalized hands`() {
        repo.insertInitialRoll(1, 1, handOf(Face.ACE, Face.ACE, Face.ACE, Face.ACE, Face.ACE))
        repo.finalizeCurrentHand(1, 1)

        repo.insertInitialRoll(1, 2, handOf(Face.KING, Face.KING, Face.KING, Face.KING, Face.KING))

        val finals = repo.getFinalHands(1)
        assertEquals(1, finals.size)
        assertEquals(1, finals.first().playerId)
        assertEquals(31, finals.first().holdMask)
    }

    @Test
    fun `getFinalHands returns sorted list by playerId`() {
        repo.insertInitialRoll(1, 3, handOf(Face.NINE, Face.NINE, Face.NINE, Face.NINE, Face.NINE))
        repo.finalizeCurrentHand(1, 3)

        repo.insertInitialRoll(1, 1, handOf(Face.ACE, Face.ACE, Face.ACE, Face.ACE, Face.ACE))
        repo.finalizeCurrentHand(1, 1)

        val finals = repo.getFinalHands(1)
        assertEquals(listOf(1, 3), finals.map { it.playerId })
    }

    @Test
    fun `clear removes all hands`() {
        repo.insertInitialRoll(1, 99, handOf(Face.QUEEN, Face.QUEEN, Face.QUEEN, Face.QUEEN, Face.QUEEN))
        assertEquals(1, hands.size)
        repo.clear()
        assertTrue(hands.isEmpty())
    }

    @Test
    fun `getFinalHands ignores unfinalized or duplicate player hands`() {
        repo.insertInitialRoll(1, 1, handOf(Face.JACK, Face.JACK, Face.JACK, Face.JACK, Face.JACK))
        repo.insertReroll(1, 1, 2, handOf(Face.KING, Face.KING, Face.KING, Face.KING, Face.KING))
        repo.finalizeCurrentHand(1, 1)

        repo.insertInitialRoll(1, 2, handOf(Face.NINE, Face.NINE, Face.NINE, Face.NINE, Face.NINE))

        val finals = repo.getFinalHands(1)
        assertEquals(1, finals.size)
        assertEquals(1, finals.first().playerId)
        assertEquals(31, finals.first().holdMask)
    }
}
