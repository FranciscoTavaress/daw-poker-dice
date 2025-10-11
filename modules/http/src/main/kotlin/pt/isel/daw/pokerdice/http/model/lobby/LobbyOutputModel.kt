package pt.isel.daw.pokerdice.http.model.lobby

import pt.isel.daw.pokerdice.domain.sketch.Lobby

data class LobbyOutputModel(
    val name: String,
    val description: String,
    val hostName: String,
    val state: String,
    val currentPlayers: MutableList<String>,
    val matchSetup: Lobby.MatchSettings
)