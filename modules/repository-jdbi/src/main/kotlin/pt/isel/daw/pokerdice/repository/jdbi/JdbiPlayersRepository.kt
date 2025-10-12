package pt.isel.daw.pokerdice.repository.jdbi

import org.jdbi.v3.core.Handle
import pt.isel.daw.pokerdice.domain.sketch.Player
import pt.isel.daw.pokerdice.repository.game.PlayerRepository
import java.util.*

class JdbiPlayersRepository(
    private val handle: Handle
): PlayerRepository {
    override fun createPlayer(userId: Int, lobbyId: UUID, balance: Int): UUID {
        val now = System.currentTimeMillis()

        return handle.createUpdate(
            """
            INSERT INTO Lobbies (user_id, lobby_id, state, balance,created_at, updated_at)
            VALUES (:user_id, :lobby_id, :state, :balance, :created_at, :updated_at)
            """.trimIndent()
        )
            .bind("user_id", userId)
            .bind("lobby_id", lobbyId)
            .bind("state", Player.PlayerState.WaitingForMatchStart)
            .bind("balance", balance)
            .bind("createdAt", now)
            .bind("updatedAt", now)
            .executeAndReturnGeneratedKeys("id")
            .mapTo(UUID::class.java)
            .one()
    }

    override fun isUserInAnyLobby(id: Int): Boolean {
        TODO("Not yet implemented")
    }

    override fun findById(id: Int): Player? {
        TODO("Not yet implemented")
    }

    override fun findAll(): List<Player> {
        TODO("Not yet implemented")
    }

    override fun save(entity: Player) {
        TODO("Not yet implemented")
    }

    override fun deleteById(id: Int) {
        TODO("Not yet implemented")
    }

    override fun clear() {
        TODO("Not yet implemented")
    }
}