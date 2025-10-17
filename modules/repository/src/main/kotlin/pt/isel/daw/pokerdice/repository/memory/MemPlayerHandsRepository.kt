package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.repository.game.PlayerHandsRepository

@Repository
@Profile("In-Memory")
class MemPlayerHandsRepository(): PlayerHandsRepository {
    override fun insertInitialRoll(roundId: Int, playerId: Int, newHand: String): Int {
        TODO("Not yet implemented")
    }

    override fun insertReroll(
        roundId: Int,
        playerId: Int,
        nextTry: Int,
        newHand: String
    ): Int {
        TODO("Not yet implemented")
    }

    override fun finalizeCurrentHand(roundId: Int, playerId: Int) {
        TODO("Not yet implemented")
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
}