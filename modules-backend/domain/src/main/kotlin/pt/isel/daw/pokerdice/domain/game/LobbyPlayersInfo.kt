package pt.isel.daw.pokerdice.domain.game

data class LobbyPlayersInfo(
    val lobbyName: String,
    val lobbyState: String,
    val players: List<PlayerInfo>,
) {
    data class PlayerInfo(
        val username: String,
        val playerId: Int,
    )
}
