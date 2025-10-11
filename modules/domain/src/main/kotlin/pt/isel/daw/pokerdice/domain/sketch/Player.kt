package pt.isel.daw.pokerdice.domain.sketch

import java.util.UUID

class Player(
    val playerId: UUID
) {
    //TODO()
    var state: PlayerState = PlayerState.RoundOver
        private set

    fun updateState() {
        //TODO: implement state transitions
    }


    sealed class PlayerState {
        data class WaitingForTurn(val roundNr: Int) : PlayerState()
        data class MyTurn(val roundNr: Int, val hand: Hand, val nOfRepetition: Int) : PlayerState()
        data class WaitingForResults(val handSet: String, val points: Int) : PlayerState()
        data object RoundOver : PlayerState()
    }
}