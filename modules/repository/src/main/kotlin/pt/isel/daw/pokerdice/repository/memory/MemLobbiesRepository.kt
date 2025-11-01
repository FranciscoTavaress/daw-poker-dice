package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.LobbyPlayersInfo
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.general.Description
import pt.isel.daw.pokerdice.domain.general.Name
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import java.util.UUID

@Repository
@Profile("in-memory")
open class MemLobbiesRepository(
    private val lobbies: MutableList<Lobby>,
    private val users: MutableList<User>,
    private val players: MutableList<Player>,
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
        val lobbyId = UUID.randomUUID()
        val now = System.currentTimeMillis()

        val hostUser =
            users.find { it.id == host.id }
                ?: throw IllegalArgumentException("Host user with id ${host.id} not found")

        val lobby =
            Lobby(
                id = lobbyId,
                name = Name(name),
                description = Description(description),
                host = hostUser,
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
        val now = System.currentTimeMillis()
        lobbies.replaceAll { lobby ->
            if (lobby.id == lobbyId) {
                lobby.copy(
                    state = state,
                    updatedAt = now,
                )
            } else {
                lobby
            }
        }
    }

    override fun findByName(name: String): Lobby? =
        lobbies.firstOrNull { it.name.value == name }?.let { lobby ->
            users.find { it.id == lobby.host.id }?.let { hostUser ->
                lobby.copy(host = hostUser)
            }
        }

    override fun isLobbyNameTaken(name: String): Boolean = lobbies.any { it.name == Name(name) }

    override fun findLobbyByUUID(lobbyId: UUID): Lobby? = lobbies.find { it.id == lobbyId }

    override fun findAll(): List<Lobby> =
        lobbies
            .mapNotNull { lobby ->
                users.find { it.id == lobby.host.id }?.let { hostUser ->
                    lobby.copy(host = hostUser)
                }
            }
            .sortedByDescending { it.createdAt }


    override fun getLobbyInfo(lobbyId: UUID): LobbyPlayersInfo? {
        val lobby = lobbies.find { it.id == lobbyId } ?: return null
        if(lobby.state is Lobby.LobbyState.ClosedByHost) return null
        val playersInLobby = players.filter { it.lobbyId == lobbyId && it.state !is Player.PlayerState.PlayerOffline }
        val playerInfos =
            playersInLobby.map { player ->
                val user = users.find { it.id == player.userId }!!
                LobbyPlayersInfo.PlayerInfo(username = user.username, playerId = player.id)
            }

        return LobbyPlayersInfo(lobby.name.value, lobby.state.toDbValue(), playerInfos)
    }


    override fun clear() {
        lobbies.clear()
        users.clear()
    }
}
