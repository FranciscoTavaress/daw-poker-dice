package pt.isel.http.model.lobby

import pt.isel.domain.match.MatchSetup


data class LobbyOutput(
    val name: String,
    val description: String,
    val hostName: String,
    val state: String,
    val currentPlayers: MutableList<String>,
    val matchSetup: MatchSetup
)