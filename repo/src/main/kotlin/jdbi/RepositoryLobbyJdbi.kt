package pt.isel.repo.jdbi

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.kotlin.mapTo
import org.slf4j.LoggerFactory
import pt.isel.domain.general.Description
import pt.isel.domain.general.Id
import pt.isel.domain.general.Name
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.lobby.LobbyState
import pt.isel.domain.match.MatchSetup
import pt.isel.domain.user.User
import pt.isel.repo.RepositoryLobby

class RepositoryLobbyJdbi(
    private val handle: Handle,
) : RepositoryLobby {
    override fun findById(id: Int): Lobby? =
        handle
            .createQuery("SELECT * FROM dbo.lobby WHERE id = :id")
            .bind("id", id)
            .mapTo<Lobby>()
            .findOne()
            .orElse(null)

    override fun findAll(): List<Lobby> =
        handle
            .createQuery("SELECT * FROM dbo.users")
            .mapTo<Lobby>()
            .list()

    override fun save(entity: Lobby) {
        handle.createUpdate(
            """
        UPDATE dbo.lobby
        SET
            name         = :name,
            description  = :description,
            host_id      = :hostId,
            state        = :state,
            max_players  = :maxPlayers,
            num_rounds   = :numRounds
        WHERE id = :id
        """.trimIndent()
        )
            .bindBean(entity)
            .execute()
    }

    override fun deleteById(id: Int) {
        handle
            .createUpdate("DELETE FROM dbo.lobby WHERE id = :id")
            .bind("id", id)
            .execute()
    }


    override fun clear() {
        handle.createUpdate("DELETE FROM dbo.lobby").execute()
    }

    override fun createLobby(
        name: String,
        description: String,
        host: User,
        maxPlayers: Int,
        numRounds: Int
    ): Lobby {
        val generatedId: Int = handle
            .createUpdate(
                """
            INSERT INTO dbo.lobby (name, description, host_id, state, max_players, num_rounds)
            VALUES (:name, :description, :hostId, :state, :maxPlayers, :numRounds)
            """.trimIndent()
            )
            .bind("name", name)
            .bind("description", description)
            .bind("hostId", host.id)
            .bind("state", LobbyState.WaitingForPlayers)
            .bind("maxPlayers", maxPlayers)
            .bind("numRounds", numRounds)
            .executeAndReturnGeneratedKeys("id")
            .mapTo(Int::class.java)
            .one()

        return Lobby(
            id = Id(generatedId),
            name = Name(name),
            description = Description(description),
            host = host,
            state = LobbyState.WaitingForPlayers,
            currentPlayers = mutableListOf(host),
            matchSetup = MatchSetup(maxPlayers, numRounds)
        )

    }


    override fun joinLobby(lobbyId: Int, authUser: User): Lobby {
        TODO("Not yet implemented")
    }

    override fun exitLobby(lobbyId: Int, authUser: User) {
        TODO("Not yet implemented")
    }

    override fun findByName(name: String): Lobby? {
        TODO("Not yet implemented")
    }

    companion object {
        private val logger = LoggerFactory.getLogger(RepositoryLobbyJdbi::class.java)
    }
}