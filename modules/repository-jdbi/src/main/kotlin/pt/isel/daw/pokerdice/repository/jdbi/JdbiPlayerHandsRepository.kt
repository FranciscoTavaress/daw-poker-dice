package pt.isel.daw.pokerdice.repository.jdbi

import org.jdbi.v3.core.Handle
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.repository.game.PlayerHandsRepository

@Repository
@Profile("Jdbi")
class JdbiPlayerHandsRepository(
    private val handle: Handle
) : PlayerHandsRepository {


    override fun insertInitialRoll(roundId: Int, playerId: Int, newHand: String): Int =
        insertTry(roundId, playerId, numTry = 1, newHand = newHand, holdMask = null)

    override fun insertReroll(roundId: Int, playerId: Int, nextTry: Int, newHand: String): Int =
        insertTry(roundId, playerId, numTry = nextTry, newHand = newHand, holdMask = null)

    override fun finalizeCurrentHand(roundId: Int, playerId: Int) {
        TODO("Not yet implemented")
    }

    private fun insertTry(
        roundId: Int,
        playerId: Int,
        numTry: Int,                 // 1..3
        newHand: String,         // "AKAT9"
        holdMask: Int?
    ): Int {
        TODO()
    }


    override fun updateHoldMaskOfLastPlay(
        roundId: Int,
        playerId: Int,
        numTry: Int,
        holdMask: Int
    ) {
        TODO("Not yet implemented")
    }

    override fun existsAny(roundId: Int, playerId: Int): Boolean {
        TODO("Not yet implemented")
    }

    override fun getLastHand(
        roundInt: Int,
        playerId: Int
    ): PlayerHand? {
        TODO("Not yet implemented")
    }

    override fun getPlayerTries(roundId: Int, playerId: Int): Int {
        TODO("Not yet implemented")
    }

    override fun getLast(roundInt: Int, playerId: Int): PlayerHand {
        TODO("Not yet implemented")
    }
}