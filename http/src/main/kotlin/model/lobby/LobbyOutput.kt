package pt.isel.http.model.lobby


data class LobbyOutput(
    val name: String,
    val description: String,
    val state: String,
    val matchSetup: String
)