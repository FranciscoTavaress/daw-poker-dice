package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.PlayerHand


interface PlayerHandsRepository {

    fun insertInitialRoll(roundId: Int, playerId: Int, newHand: String) : Int

    fun insertReroll(roundId: Int, playerId: Int, nextTry: Int, newHand: String): Int

    fun updateHoldMaskOfLastPlay(roundId: Int, playerId: Int, numTry: Int, holdMask: Int)

    fun existsAny(roundId: Int, playerId: Int) : Boolean

    fun maxTry(roundId: Int, playerId: Int) : Int

    fun getLast(roundInt: Int, playerId: Int) : PlayerHand
}