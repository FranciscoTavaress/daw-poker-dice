package pt.isel.daw.pokerdice.domain.game

import java.util.UUID

data class Player(
    val id: Int,
    val userId: Int,
    val lobbyId: UUID,
    val state: PlayerState,
    val gameState: GameState,
    val balance: Int,
    val createdAt: Long? = null,
    val updatedAt: Long? = null,
) {

    val isTurn get () = gameState is GameState.Turn
    val isExcluded get() = gameState is GameState.Excluded

    sealed class PlayerState {
        data object WaitingInLobby : PlayerState()
        data object CurrentlyPlaying : PlayerState()
        data object PlayerOffline : PlayerState()

        companion object {
            fun fromDbState(value: String): PlayerState = when (value) {
                "waiting" -> WaitingInLobby
                "playing" -> CurrentlyPlaying
                "offline" -> PlayerOffline
                else -> throw IllegalArgumentException("Invalid player state: $value")
            }
        }
    }

    sealed class GameState {
        data object NotInGame : GameState()
        data object WaitingForRound : GameState()
        data object AlreadyPlayed : GameState()
        data object WaitingForTurn : GameState()
        data object Turn : GameState()
        data object Excluded : GameState()


        companion object {
            fun fromDbState(value: String): GameState = when (value) {
                "not_in_game" -> NotInGame
                "waiting_for_round" -> WaitingForRound
                "already_played" -> AlreadyPlayed
                "waiting_turn" -> WaitingForTurn
                "turn" -> Turn
                "excluded" -> Excluded
                else -> throw IllegalArgumentException("Invalid game state: $value")
            }
        }
    }
}