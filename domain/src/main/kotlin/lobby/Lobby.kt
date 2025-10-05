package pt.isel.domain.lobby

import pt.isel.domain.general.Description
import pt.isel.domain.general.Id
import pt.isel.domain.general.Name
import pt.isel.domain.match.MatchSetup

data class Lobby(
    val id: Id,
    val name: Name,
    val description: Description,
    var state: LobbyState,
    val matchSetup: String//MatchSetup
) {

}