package pt.isel.domain.match

sealed class PlayerState {
    data object PLAYING: PlayerState()
    data object LOSER: PlayerState()
    data object DISCONNECTED: PlayerState()
    data object WINNER: PlayerState()
}