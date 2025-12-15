package pt.isel

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import java.util.UUID

@Repository
@Profile("Jdbi")
class JdbiPlayersRepository(
    private val handle: Handle,
) : PlayersRepository {


    override fun findById(playerId: Int): Player? {
        return handle.createQuery(
            """
        SELECT 
            id,
            user_id,
            lobby_id,
            state,
            game_state,
            balance,
            created_at,
            updated_at
        FROM dbo.Players
        WHERE id = :playerId
        """.trimIndent(),
        )
            .bind("playerId", playerId)
            .mapTo<Player>()
            .firstOrNull()
    }

    override fun usernameOfPlayer(playerId: Int): String? {
        return  handle.createQuery(
            """
        SELECT u.username
        FROM dbo.Players p
        JOIN dbo.Users   u ON u.id = p.user_id
        WHERE p.id = :playerId
        """
        )
            .bind("playerId", playerId)
            .mapTo(String::class.java)
            .singleOrNull()
    }

    override fun createPlayer(
        userId: Int,
        lobbyId: UUID,
        balance: Int,
    ): Int {
        val now = System.currentTimeMillis()
        return handle.createUpdate(
            """
            INSERT INTO dbo.Players (user_id, lobby_id, state, game_state, balance, created_at, updated_at)
            VALUES (:user_id, :lobby_id, :state, :game_state, :balance, :created_at, :updated_at)
            """.trimIndent(),
        )
            .bind("user_id", userId)
            .bind("lobby_id", lobbyId)
            .bind("state", Player.PlayerState.WaitingInLobby.toDbValue())
            .bind("game_state", Player.GameState.NotInGame.toDbValue())
            .bind("balance", balance)
            .bind("created_at", now)
            .bind("updated_at", now)
            .executeAndReturnGeneratedKeys("id")
            .mapTo<Int>()
            .one()
    }

    override fun findByUserIdInMatch(
        userId: Int,
        matchId: UUID,
    ): Player? {
        return handle.createQuery(
            """
            SELECT 
                p.id,
                p.user_id,
                p.lobby_id,
                p.state,
                p.game_state,
                p.balance,
                p.created_at,
                p.updated_at
            FROM dbo.Players p
            JOIN dbo.MatchPlayers mp ON mp.player_id = p.id
            WHERE mp.match_id = :matchId
              AND p.user_id = :userId
              AND mp.is_active = TRUE
            LIMIT 1
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("userId", userId)
            .mapTo<Player>()
            .firstOrNull()
    }

    override fun leaveLobby(
        userId: Int,
        lobbyId: UUID,
    ) {
        val now = System.currentTimeMillis()
        handle.createUpdate(
            """ 
            UPDATE dbo.Players
            SET state = :state,
                game_state = 'not_in_game',
                updated_at = :now
            WHERE user_id = :userId AND lobby_id = :lobbyId
            """.trimIndent(),
        )
            .bind("state", Player.PlayerState.PlayerOffline.toDbValue())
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
            """.trimIndent(),
        )
            .bind("userId", userId)
            .mapTo<Boolean>()
            .first()

    override fun isPlayerInThisLobby(
        userId: Int,
        lobbyId: UUID,
    ): Boolean =
        handle.createQuery(
            """
            SELECT exists(
                select 1
                from dbo.Players
                WHERE lobby_id = :lobbyId AND user_id = :userId AND state IN ('waiting','playing')
            )
            """.trimIndent(),
        )
            .bind("lobbyId", lobbyId)
            .bind("userId", userId)
            .mapTo<Boolean>()
            .first()

    override fun countPlayersInLobby(lobbyId: UUID): Int =
        handle.createQuery(
            """
            SELECT COUNT(*)::int
            FROM dbo.Players
            WHERE lobby_id = :lobbyId 
                AND state <> 'offline'
            """.trimIndent(),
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
            WHERE lobby_id = :lobbyId AND state = 'waiting'
            """.trimIndent(),
        )
            .bind("lobbyId", lobbyId)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun updatePlayerBalance(
        playerId: Int,
        amount: Int,
    ) {
        handle.createUpdate(
            """
            UPDATE dbo.Players
            SET balance = balance + :amount,
                updated_at = :now
            WHERE id = :playerId
            """.trimIndent(),
        )
            .bind("playerId", playerId)
            .bind("amount", amount)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun updatePlayerState(
        playerId: Int,
        state: Player.GameState,
    ) {
        handle.createUpdate(
            """
            UPDATE dbo.Players
            SET game_state = :gameState,
                updated_at = :now
            WHERE id = :playerId
            """.trimIndent(),
        )
            .bind("playerId", playerId)
            .bind("gameState", state.toDbValue())
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun setAllGameState(
        matchId: UUID,
        state: Player.GameState,
    ) {
        handle.createUpdate(
            """
            UPDATE dbo.Players p
            SET game_state = :gameState,
                updated_at = :now
            WHERE p.id IN (
                SELECT mp.player_id
                FROM dbo.MatchPlayers mp
                WHERE mp.match_id = :matchId
                  AND mp.is_active = TRUE
            )
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("gameState", state.toDbValue())
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun refundAnte(
        matchId: UUID,
        ante: Int,
    ) {
        handle.createUpdate(
            """
            UPDATE dbo.Players
            SET balance = balance + :ante,
                updated_at = :now
            WHERE id IN (
                SELECT mp.player_id
                FROM dbo.MatchPlayers mp
                WHERE mp.match_id = :matchId
                  AND mp.is_active = TRUE
            )
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("ante", ante)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    // forma simplicada de obter o seat, o player_id e o respetivo balance
    override fun getActivePlayersOrdered(matchId: UUID): List<ActivePlayerMatch> {
        return handle.createQuery(
            """
            SELECT 
                mp.player_id,
                mp.seat,
                p.balance
            FROM dbo.MatchPlayers mp
            JOIN dbo.Players p ON p.id = mp.player_id
            WHERE mp.match_id = :matchId
              AND mp.is_active = TRUE
            ORDER BY mp.seat ASC
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .mapTo<ActivePlayerMatch>()
            .list()
    }

    override fun excludePlayers(
        matchId: UUID,
        playerIds: List<Int>,
    ) {

        handle.createUpdate(
            """
            UPDATE dbo.Players p
            SET game_state = 'excluded',
                updated_at = :now
            WHERE p.id = ANY(:playerIds)
              AND EXISTS (
                  SELECT 1
                  FROM dbo.MatchPlayers mp
                  WHERE mp.match_id = :matchId
                    AND mp.player_id = p.id
              )
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("playerIds", playerIds.toTypedArray())
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun debitBalances(
        matchId: UUID,
        playersIds: List<Int>,
        ante: Int,
    ) {

        handle.createUpdate(
            """
            UPDATE dbo.Players p
            SET balance = balance - :ante,
                updated_at = :now
            WHERE p.id = ANY(:playersIds)
              AND EXISTS (
                  SELECT 1
                  FROM dbo.MatchPlayers mp
                  WHERE mp.match_id = :matchId
                    AND mp.player_id = p.id
                    AND mp.is_active = TRUE
              )
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("playersIds", playersIds.toTypedArray())
            .bind("ante", ante)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun getNonOfflineState(userId: Int): Pair<String, String>? {
        return handle.createQuery(
            """
        SELECT 
            p.state,
            CASE 
                WHEN p.state = 'playing' THEN m.id
                ELSE p.lobby_id
            END as context_id
        FROM dbo.Players p
        LEFT JOIN dbo.MatchPlayers mp ON p.id = mp.player_id
        LEFT JOIN dbo.Match m ON mp.match_id = m.id AND m.state = 'started'
        WHERE p.user_id = :userId
          AND p.state IN ('waiting', 'playing')
        ORDER BY p.updated_at DESC 
        LIMIT 1
        """.trimIndent()
        )
            .bind("userId", userId)
            .map { r, _ ->
                val state = r.getString("state")
                val contextId = r.getString("context_id")

                // Returns Pair("waiting", "lobby-uuid") or Pair("playing", "match-uuid")
                state to contextId
            }
            .firstOrNull()
    }


    // verificar esta funçao mais tarde
    override fun updateAllPlayersState(
        lobbyId: UUID,
        state: Player.PlayerState,
        gameState: Player.GameState
    ) {
        handle.createUpdate(
            """
            UPDATE dbo.Players p
            SET state = :state,
                game_state = :game_state,
                balance = l.initial_balance,
                updated_at = :now
            FROM dbo.Lobbies l
            WHERE p.lobby_id = l.id
              AND l.id = :lobbyId
            """.trimIndent(),
        )
            .bind("lobbyId", lobbyId)
            .bind("state", state.toDbValue())
            .bind("game_state", gameState.toDbValue())
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun getLobbyPlayersName(lobbyId: UUID): List<String>? {
        return handle.createQuery(
            """
            SELECT u.username
            FROM dbo.Players p
            JOIN dbo.Users u ON p.user_id = u.id
            WHERE p.lobby_id = :lobbyId
                AND p.state <> 'offline'
            ORDER BY u.username
            """.trimIndent()
        )
            .bind("lobbyId", lobbyId)
            .mapTo(String::class.java)
            .list()
    }
    override fun findActiveGameInfoByUserId(userId: Int): Pair<UUID, UUID?>? {
        return handle.createQuery(
            """
        SELECT 
            p.lobby_id,
            m.id AS match_id
        FROM dbo.Players p
        -- Verifica se o jogador está numa partida ativa
        LEFT JOIN dbo.MatchPlayers mp 
            ON p.id = mp.player_id 
            AND mp.is_active = true
        -- Verifica se a partida está em estado 'started'
        LEFT JOIN dbo.Match m 
            ON mp.match_id = m.id 
            AND m.state = 'started'
        WHERE p.user_id = :userId 
          AND p.state IN ('waiting', 'playing')
        LIMIT 1
        """.trimIndent()
        )
            .bind("userId", userId)
            .map { rs, _ ->
                val lobbyId = UUID.fromString(rs.getString("lobby_id"))
                val matchIdStr = rs.getString("match_id")
                val matchId = matchIdStr?.let { UUID.fromString(it) }
                lobbyId to matchId
            }
            .findOne()
            .orElse(null)
    }

    override fun clear() {
        handle.createUpdate("DELETE FROM dbo.Players").execute()
    }
}
