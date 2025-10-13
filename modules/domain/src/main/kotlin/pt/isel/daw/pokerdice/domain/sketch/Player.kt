package pt.isel.daw.pokerdice.domain.sketch

import java.util.UUID

data class Player(
    val id: UUID? = null,
    val userId: Int,
    val lobbyId: UUID,
    val state: PlayerState, // 'waiting', 'playing', 'offline'
    val balance: Int,
    val createdAt: Long? = null,
    val updatedAt: Long? = null,
) {
    fun toDbState() : String = when (state) {
        is PlayerState.WaitingInLobby -> "waiting"
        is PlayerState.CurrentlyPlaying -> "playing"
        is PlayerState.PlayerOffline -> "offline"
    }

    sealed class PlayerState {
        data object WaitingInLobby : PlayerState()
        data object CurrentlyPlaying : PlayerState()
        data object PlayerOffline : PlayerState()
    }
}