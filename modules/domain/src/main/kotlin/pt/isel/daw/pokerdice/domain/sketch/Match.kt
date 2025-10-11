package pt.isel.daw.pokerdice.domain.sketch

import java.util.UUID

class Match(
    val id: UUID,
    val lobbyId: UUID
) {
    var state: MatchState = MatchState.Ongoing(1)
        private set

    val dices = Hand()

    var prize: Int = 0
        private set

    lateinit var currRound: Round
        private set

    fun roundManager() {
        //TODO()
    }

    sealed class MatchState {
        data class Ongoing(val currRound: Int) : MatchState()
        data class Terminated(val winnerId: UUID, val prize: Int) : MatchState()
    }
}