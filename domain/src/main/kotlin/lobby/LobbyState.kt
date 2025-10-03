package pt.isel.domain.lobby

sealed class LobbyState{
    data object WaitingForPlayers : LobbyState()
    data object FullLobby : LobbyState()
    data object Started : LobbyState()
    data object LobbyClosed : LobbyState()
}