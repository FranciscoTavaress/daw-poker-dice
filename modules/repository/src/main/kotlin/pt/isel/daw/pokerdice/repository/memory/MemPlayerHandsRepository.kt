package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.repository.game.PlayerHandsRepository

@Repository
@Profile("In-Memory")
open class MemPlayerHandsRepository(
    private val playersHand: MutableList<PlayerHand>,
) : PlayerHandsRepository {
    override fun insertInitialRoll(
        roundId: Int,
        playerId: Int,
        newHand: Hand,
    ) {
        val playerHand =
            PlayerHand(
                roundId = roundId,
                playerId = playerId,
                numTry = 1, // First try
                hand = newHand,
                holdMask = null, // No hold mask for initial roll
                createdAt = System.currentTimeMillis(),
            )

        playersHand.add(playerHand)
    }

    override fun insertReroll(
        roundId: Int,
        playerId: Int,
        nextTry: Int,
        newHand: Hand,
    ) {
        val playerHand =
            PlayerHand(
                roundId = roundId,
                playerId = playerId,
                numTry = nextTry,
                hand = newHand,
                holdMask = null, // Hold mask will be updated separately
                createdAt = System.currentTimeMillis(),
            )

        playersHand.add(playerHand)
    }

    override fun finalizeCurrentHand(
        roundId: Int,
        playerId: Int,
    ) {
        val hand =
            playersHand.last {
                it.roundId == roundId &&
                    it.playerId == playerId &&
                    it.holdMask == null
            }
        hand.numTry++
        hand.holdMask = 31
    }

    override fun updateHoldMaskOfLastPlay(
        roundId: Int,
        playerId: Int,
        numTry: Int,
        holdMask: Int,
    ) {
        val lastHand =
            playersHand
                .filter { it.roundId == roundId && it.playerId == playerId && it.numTry == numTry }
                .maxByOrNull { it.createdAt }

        lastHand?.let { hand ->
            playersHand.remove(hand)
            playersHand.add(
                hand.copy(
                    holdMask = holdMask,
                ),
            )
        }
    }

    override fun getLastHand(
        roundInt: Int,
        playerId: Int,
    ): PlayerHand? =
        playersHand
            .filter { it.roundId == roundInt && it.playerId == playerId }
            .maxByOrNull { it.numTry }

    override fun getFinalHands(roundId: Int): List<PlayerHand> {
        val playerMaxTries =
            playersHand
                .filter { it.roundId == roundId }
                .groupBy { it.playerId }
                .mapValues { (_, hands) -> hands.maxOf { it.numTry } }

        return playersHand.filter { hand ->
            hand.roundId == roundId && hand.numTry == playerMaxTries[hand.playerId]
        }
    }
}
