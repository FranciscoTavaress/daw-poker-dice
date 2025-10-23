package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.repository.game.PlayerHandsRepository

@Repository
@Profile("in-memory")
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
                numTry = 1,
                hand = newHand,
                holdMask = null,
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
                holdMask = null,
                createdAt = System.currentTimeMillis(),
            )

        playersHand.add(playerHand)
    }

    override fun finalizeCurrentHand(
        roundId: Int,
        playerId: Int,
    ) {
        val now = System.currentTimeMillis()
        val lastHand = getLastUnfinalizedHand(roundId, playerId)

        lastHand?.let { hand ->
            playersHand.remove(hand)
            playersHand.add(
                hand.copy(
                    holdMask = 31,
                    createdAt = now,
                ),
            )
        }
    }

    override fun updateHoldMaskOfLastPlay(
        roundId: Int,
        playerId: Int,
        numTry: Int,
        holdMask: Int,
    ) {
        val now = System.currentTimeMillis()
        val lastHand =
            playersHand
                .filter {
                    it.roundId == roundId &&
                        it.playerId == playerId &&
                        it.numTry == numTry &&
                        it.holdMask == null
                }
                .maxByOrNull { it.createdAt }

        lastHand?.let { hand ->
            playersHand.remove(hand)
            playersHand.add(
                hand.copy(
                    holdMask = holdMask,
                    createdAt = now,
                ),
            )
        }
    }

    override fun getLastHand(
        roundId: Int,
        playerId: Int,
    ): PlayerHand? {
        return playersHand
            .filter { it.roundId == roundId && it.playerId == playerId }
            .maxByOrNull { it.numTry }
    }

    override fun getFinalHands(roundId: Int): List<PlayerHand> {
        // Get the latest hand for each player in the round
        val latestHandsByPlayer =
            playersHand
                .filter { it.roundId == roundId }
                .groupBy { it.playerId }
                .mapValues { (_, hands) -> hands.maxByOrNull { it.numTry } }
                .values
                .filterNotNull()

        // Return only hands that are finalized (holdMask = 31)
        return latestHandsByPlayer
            .filter { it.holdMask == 31 }
            .sortedBy { it.playerId }
    }

    override fun clear() {
        playersHand.clear()
    }

    private fun getLastUnfinalizedHand(
        roundId: Int,
        playerId: Int,
    ): PlayerHand? {
        return playersHand
            .filter {
                it.roundId == roundId &&
                    it.playerId == playerId &&
                    it.holdMask == null
            }
            .maxByOrNull { it.numTry }
    }


}
