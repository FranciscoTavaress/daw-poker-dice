package pt.isel.daw.pokerdice.domain.sketch

import java.util.UUID

class Round(
    val roundId: UUID,
    val nr: Int,
    val matchId: UUID
) {
    val players = mutableSetOf<UUID>()//players can be without balance.
    var state = RoundState.Ongoing(players.random())//todo
        private set

    lateinit var highestHand: Hand
        private set

    fun roundManager() {
        //TODO()
    }
    sealed class RoundState {
        data class Ongoing(val turnId: UUID) : RoundState()
        data class Completed(val winnerId: UUID, val prize: Int) : RoundState()
    }
}