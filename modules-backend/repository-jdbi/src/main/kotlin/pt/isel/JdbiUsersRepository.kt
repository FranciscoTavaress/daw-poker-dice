package pt.isel

import kotlinx.datetime.Instant
import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.kotlin.mapTo
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.Token
import pt.isel.daw.pokerdice.domain.users.TokenValidationInfo
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.UsersRepository

@Repository
@Profile("Jdbi")
class JdbiUsersRepository(
    private val handle: Handle,
) : UsersRepository {
    override fun getUserByUsername(username: String): User? =
        handle.createQuery("select * from dbo.Users where username = :username")
            .bind("username", username)
            .mapTo<User>()
            .singleOrNull()

    override fun storeUser(
        username: String,
        passwordValidation: PasswordValidationInfo,
    ): Int =
        handle.createUpdate(
            """
            insert into dbo.Users (username, password_validation) values (:username, :password_validation)
            """,
        )
            .bind("username", username)
            .bind("password_validation", passwordValidation.validationInfo)
            .executeAndReturnGeneratedKeys()
            .mapTo<Int>()
            .one()

    override fun getAll(): List<User> {
        TODO("Not yet implemented")
    }

    override fun isUserStoredByUsername(username: String): Boolean =
        handle.createQuery("select count(*) from dbo.Users where username = :username")
            .bind("username", username)
            .mapTo<Int>()
            .single() == 1

    override fun createToken(
        token: Token,
        maxTokens: Int,
    ) {
        val deletions =
            handle.createUpdate(
                """
                delete from dbo.Tokens 
                where user_id = :user_id 
                    and token_validation in (
                        select token_validation from dbo.Tokens where user_id = :user_id 
                            order by last_used_at desc offset :offset
                    )
                """.trimIndent(),
            )
                .bind("user_id", token.userId)
                .bind("offset", maxTokens - 1)
                .execute()

        logger.info("{} tokens deleted when creating new token", deletions)

        handle.createUpdate(
            """
            insert into dbo.Tokens(user_id, token_validation, created_at, last_used_at) 
            values (:user_id, :token_validation, :created_at, :last_used_at)
            """.trimIndent(),
        )
            .bind("user_id", token.userId)
            .bind("token_validation", token.tokenValidationInfo.validationInfo)
            .bind("created_at", token.createdAt.epochSeconds)
            .bind("last_used_at", token.lastUsedAt.epochSeconds)
            .execute()
    }

    override fun revokeUserTokens(userId: Int): Int {
        return handle.createUpdate(
            """
        delete from dbo.Tokens
        where user_id = :user_id
        """.trimIndent()
        )
            .bind("user_id", userId)
            .execute()
    }

    override fun updateTokenLastUsed(
        token: Token,
        now: Instant,
    ) {
        handle.createUpdate(
            """
            update dbo.Tokens
            set last_used_at = :last_used_at
            where token_validation = :validation_information
            """.trimIndent(),
        )
            .bind("last_used_at", now.epochSeconds)
            .bind("validation_information", token.tokenValidationInfo.validationInfo)
            .execute()
    }

    override fun getTokenByTokenValidationInfo(tokenValidationInfo: TokenValidationInfo): Pair<User, Token>? =
        handle.createQuery(
            """
                select id, username, password_validation, token_validation, created_at, last_used_at
                from dbo.Users as users 
                inner join dbo.Tokens as tokens 
                on users.id = tokens.user_id
                where token_validation = :validation_information
            """,
        )
            .bind("validation_information", tokenValidationInfo.validationInfo)
            .mapTo<UserAndTokenModel>()
            .singleOrNull()
            ?.userAndToken

    override fun removeTokenByValidationInfo(tokenValidationInfo: TokenValidationInfo): Int {
        return handle.createUpdate(
            """
                delete from dbo.Tokens
                where token_validation = :validation_information
            """,
        )
            .bind("validation_information", tokenValidationInfo.validationInfo)
            .execute()
    }

    override fun findById(userId: Int): User? {
        TODO("Not yet implemented")
    }

    private data class UserAndTokenModel(
        val id: Int,
        val username: String,
        val passwordValidation: PasswordValidationInfo,
        val tokenValidation: TokenValidationInfo,
        val createdAt: Long,
        val lastUsedAt: Long,
    ) {
        val userAndToken: Pair<User, Token>
            get() =
                Pair(
                    User(id, username, passwordValidation),
                    Token(
                        tokenValidation,
                        id,
                        Instant.fromEpochSeconds(createdAt),
                        Instant.fromEpochSeconds(lastUsedAt),
                    ),
                )
    }

    override fun getUserStats(userId: Int): Map<String, String>? {
        return handle.createQuery(
            """
        SELECT
            -- 1. Total de Jogos (Entradas na tabela Players)
            (SELECT COUNT(*) FROM dbo.Players WHERE user_id = :uid) AS games_played,
            
            -- 2. Partidas Ganhas
            (SELECT COUNT(*) 
             FROM dbo.Match m 
             JOIN dbo.Players p ON m.winner = p.id 
             WHERE p.user_id = :uid) AS matches_won,
             
            -- 3. Rondas Ganhas
            (SELECT COUNT(*) 
             FROM dbo.Round r 
             JOIN dbo.Players p ON r.winner_id = p.id 
             WHERE p.user_id = :uid) AS rounds_won,
             
            -- 4. Lobbies Criados
            (SELECT COUNT(*) FROM dbo.Lobbies WHERE host_id = :uid) AS lobbies_hosted,
            
            -- 5. Convites Criados
            (SELECT COUNT(*) FROM dbo.Invitations WHERE created_by = :uid) AS invitations_created,
            
            -- 6. Mãos Épicas (Five of a Kind: Regex verifica 5 caracteres iguais)
            (SELECT COUNT(*) 
             FROM dbo.PlayersHands ph 
             JOIN dbo.Players p ON ph.player_id = p.id 
             WHERE p.user_id = :uid 
               AND ph.hand ~ '^(.)\1{4}$') AS epic_hands,
               
            -- 7. Saldo Total Acumulado
            COALESCE((SELECT SUM(balance) FROM dbo.Players WHERE user_id = :uid), 0) AS total_balance
        """.trimIndent()
        )
            .bind("uid", userId)
            .map { rs, _ ->
                val gamesPlayed = rs.getInt("games_played")
                val matchesWon = rs.getInt("matches_won")

                // Cálculo da percentagem de vitórias "on-the-fly"
                val winRate = if (gamesPlayed > 0) {
                    val pct = (matchesWon.toDouble() / gamesPlayed.toDouble()) * 100
                    "%.1f%%".format(pct)
                } else {
                    "0%"
                }

                // Retorna o Map diretamente, sem Data Class
                mapOf(
                    "Games Played" to gamesPlayed.toString(),
                    "Matches Won" to matchesWon.toString(),
                    "Win Rate" to winRate,
                    "Rounds Won" to rs.getString("rounds_won"),
                    "Lobbies Hosted" to rs.getString("lobbies_hosted"),
                    "Invites Sent" to rs.getString("invitations_created"),
                    "Five of a Kinds" to rs.getString("epic_hands"),
                    "Total Balance" to rs.getString("total_balance")
                )
            }
            .singleOrNull()
    }

    override fun clear() {
        handle.createUpdate("DELETE FROM dbo.Users").execute()
    }

    companion object {
        private val logger = LoggerFactory.getLogger(JdbiUsersRepository::class.java)
    }
}
