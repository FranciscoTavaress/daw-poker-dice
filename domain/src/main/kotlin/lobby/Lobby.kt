package pt.isel.domain.lobby

import pt.isel.domain.general.Description
import pt.isel.domain.general.Id
import pt.isel.domain.general.Name
import pt.isel.domain.match.MatchSetup
import pt.isel.domain.user.User

data class Lobby(
    val id: Id,
    val name: Name,
    val description: Description,
    val host: User,
    var state: LobbyState,
    val currentPlayers: MutableList<User> = mutableListOf(),
    val matchSetup: MatchSetup,
) {

}