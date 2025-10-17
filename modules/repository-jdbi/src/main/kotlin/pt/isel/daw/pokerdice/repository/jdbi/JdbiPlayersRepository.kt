package pt.isel.daw.pokerdice.repository.jdbi

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import java.util.*

@Repository
@Profile("Jdbi")
class JdbiPlayersRepository(
    private val handle: Handle
): PlayersRepository {

    override fun createPlayer(userId: Int, lobbyId: UUID, balance: Int): UUID {
        val now = System.currentTimeMillis()
        val defaultDbState = "waiting"
        return handle.createUpdate(
            """
            INSERT INTO dbo.Players (user_id, lobby_id, state, balance,created_at, updated_at)
            VALUES (:user_id, :lobby_id, :state, :balance, :created_at, :updated_at)
            """.trimIndent()
        )
            .bind("user_id", userId)
            .bind("lobby_id", lobbyId)
            .bind("state", defaultDbState)
            .bind("balance", balance)
            .bind("createdAt", now)
            .bind("updatedAt", now)
            .executeAndReturnGeneratedKeys("id")
            .mapTo(UUID::class.java)
            .one()
    }

    override fun findByUserIdInMatch(
        userId: Int,
        matchId: UUID
    ): Player? {
        TODO("Not yet implemented")
    }

    override fun leaveLobby(userId: Int, lobbyId: UUID) {
        val now = System.currentTimeMillis()
        handle.createUpdate(
            """ 
                UPDATE dbo.Players
                SET state = :state,
                    updated_at = :now
                WHERE user_id = :userId AND lobby_id = :lobbyId
            """.trimIndent()
        )
            .bind("state", "offline")
            .bind("now", now)
            .bind("userId", userId)
            .bind("lobbyId", lobbyId)
            .execute()
    }

    override fun isPlayerInAnyLobby(userId: Int): Boolean =
        handle.createQuery(
            """
        select exists(
          select 1
          from dbo.Players
          where user_id = :userId
            and state in ('waiting', 'playing')
        )
        """.trimIndent()
        )
            .bind("userId", userId)
            .mapTo<Boolean>()
            .first()


    override fun isPlayerInThisLobby(userId: Int, lobbyId: UUID): Boolean =
        handle.createQuery(
            """
        SELECT exists(
            select 1
            from dbo.Players
            WHERE lobby_id = :lobbyId AND user_id = :userId AND state IN ('waiting','playing')
        )
        """.trimIndent()
        )
            .bind("lobbyId", lobbyId)
            .bind("userId", userId)
            .mapTo<Boolean>()
            .first()



    override fun countPlayerInLobby(lobbyId: UUID): Int =
        handle.createQuery(
            """
        SELECT COUNT(*)::int
        FROM dbo.Players
        WHERE lobby_id = :lobbyId AND state IN ('waiting', 'playing')
        """.trimIndent()
        )
            .bind("lobbyId", lobbyId)
            .mapTo<Int>()
            .one()


    override fun markPlayersAsPlaying(lobbyId: UUID) {
        handle.createUpdate(
            """
        UPDATE dbo.Players
        SET state = 'playing',
            game_state = 'waiting_for_round',
            updated_at = :now
        WHERE lobby_id = :lobbyId AND state IN ('waiting')
        """.trimIndent()
        )
            .bind("lobbyId", lobbyId)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun findPlayerByUUID(playerId: Int): Player? {
        TODO("Not yet implemented")
    }

    override fun updatePlayerBalance(playerId: Int, newBalance: Int) {
        TODO("Not yet implemented")
    }

    override fun updatePlayerState(playerId: Int, state: String) {
        TODO("Not yet implemented")
    }

    override fun updateGameState(playerId: Int, newState: String) {
        TODO("Not yet implemented")
    }
}