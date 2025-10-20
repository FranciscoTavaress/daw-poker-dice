package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.general.Description
import pt.isel.daw.pokerdice.domain.general.Name
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import java.util.*

@Repository
@Profile("In-Memory")
open class MemLobbiesRepository(
    private val lobbies: MutableList<Lobby>,
) : LobbiesRepository {
    override fun createLobby(
        name: String,
        description: String,
        host: User,
        expectedPlayers: Int,
        rounds: Int,
        initialBalance: Int,
        ante: Int,
    ): UUID {
        if (isLobbyNameTaken(name)) {
            throw IllegalArgumentException("Lobby name '$name' is already taken")
        }

        val lobbyId = UUID.randomUUID()
        val now = System.currentTimeMillis()

        val lobby =
            Lobby(
                id = lobbyId,
                name = Name(name),
                description = Description(description),
                host = host,
                state = Lobby.LobbyState.WaitingForPlayers,
                matchSettings =
                    Lobby.MatchSettings(
                        maxRounds = rounds,
                        maxPlayers = expectedPlayers,
                        ante = ante,
                        initialBalance = initialBalance,
                    ),
                createdAt = now,
                updatedAt = now,
            )
        lobbies.add(lobby)
        return lobbyId
    }

    override fun updateLobbyState(
        lobbyId: UUID,
        state: Lobby.LobbyState,
    ) {
        val lobby = findLobbyByUUID(lobbyId) ?: throw NoSuchElementException("Lobby with id $lobbyId not found")

        // Remove the old lobby and add the updated one
        lobby.state = state
        lobby.updatedAt = System.currentTimeMillis()
    }

    override fun findByName(name: String): Lobby? = lobbies.firstOrNull { it.name == Name(name) }

    override fun isLobbyNameTaken(name: String): Boolean = lobbies.any { it.name == Name(name) }

    override fun findLobbyByUUID(lobbyId: UUID): Lobby? = lobbies.find { it.id == lobbyId }

    override fun findAll(): List<Lobby> = lobbies.toList()
}
