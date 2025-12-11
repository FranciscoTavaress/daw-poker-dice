package pt.isel.daw.pokerdice.repository.game

import kotlinx.datetime.Instant
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.Token
import pt.isel.daw.pokerdice.domain.users.TokenValidationInfo
import pt.isel.daw.pokerdice.domain.users.User

@Repository
interface UsersRepository {
    fun storeUser(
        username: String,
        passwordValidation: PasswordValidationInfo,
    ): Int

    fun getAll(): List<User>

    fun getUserByUsername(username: String): User?

    fun getTokenByTokenValidationInfo(tokenValidationInfo: TokenValidationInfo): Pair<User, Token>?

    fun isUserStoredByUsername(username: String): Boolean

    fun createToken(
        token: Token,
        maxTokens: Int,
    )

    fun revokeUserTokens(userId: Int): Int

    fun updateTokenLastUsed(
        token: Token,
        now: Instant,
    )

    fun removeTokenByValidationInfo(tokenValidationInfo: TokenValidationInfo): Int

    fun findById(userId: Int): User?
    fun getUserStats(userId: Int): Map<String, String>?
    fun clear()
}
