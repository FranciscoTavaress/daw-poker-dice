package pt.isel.http.model.lobby

data class LobbyInput (
    val name: String,
    val description: String,
    val maxPlayers: Int,
    val numRounds: Int,
)