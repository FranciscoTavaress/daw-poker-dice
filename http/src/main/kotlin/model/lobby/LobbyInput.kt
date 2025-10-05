package pt.isel.http.model.lobby

data class LobbyInput (
    val name: String,
    val description: String,
    val matchSetup: String,
)