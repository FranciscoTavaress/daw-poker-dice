package pt.isel.daw.pokerdice.http.model.lobby

data class LobbyInputModel(
    val name: String,
    val description: String,
    val expectedPlayers: Int,
    val rounds: Int,
    val initialBalance: Int,
    val ante: Int,
)
