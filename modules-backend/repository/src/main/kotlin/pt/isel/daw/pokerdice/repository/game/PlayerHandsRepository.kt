package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.game.PlayerHand

interface PlayerHandsRepository {
    fun insertInitialRoll(
        roundId: Int,
        playerId: Int,
        newHand: Hand,
    )

    fun insertReroll(
        roundId: Int,
        playerId: Int,
        nextTry: Int,
        newHand: Hand,
    )

    fun finalizeCurrentHand(
        roundId: Int,
        playerId: Int,
    )

    fun updateHoldMaskOfLastPlay(
        roundId: Int,
        playerId: Int,
        numTry: Int,
        holdMask: Int,
    )

    fun getLastHand(
        roundId: Int,
        playerId: Int,
    ): PlayerHand?

    fun getFinalHands(roundId: Int): List<PlayerHand>

    fun clear()
}
