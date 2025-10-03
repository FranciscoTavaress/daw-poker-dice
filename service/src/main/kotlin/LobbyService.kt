package pt.isel.service

import org.springframework.stereotype.Component
import pt.isel.domain.general.Description
import pt.isel.domain.general.Name
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.match.MatchSetup
import pt.isel.repo.RepositoryLobby

@Component
class LobbyService(
    private val lobbyRepo: RepositoryLobby,
){


    fun createLobby(
        name: Name,
        description: Description,
        matchSetup: MatchSetup,
    ) : Lobby {
        return lobbyRepo.createLobby(name, description, matchSetup)
    }
}