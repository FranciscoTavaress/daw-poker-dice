package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.PlayerHand


interface PlayerHandsRepository {

    fun insertInitialRoll(roundId: Int, playerId: Int, newHand: String) : Int

    fun insertReroll(roundId: Int, playerId: Int, nextTry: Int, newHand: String): Int

    fun finalizeCurrentHand(roundId: Int, playerId: Int)

    fun updateHoldMaskOfLastPlay(roundId: Int, playerId: Int, numTry: Int, holdMask: Int)

    fun existsAny(roundId: Int, playerId: Int) : Boolean

    fun getLastHand(roundInt: Int, playerId: Int) : PlayerHand?

    fun getFinalHands(roundId: Int) : List<PlayerHand>
}