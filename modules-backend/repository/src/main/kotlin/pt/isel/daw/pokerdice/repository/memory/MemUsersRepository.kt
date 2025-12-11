package pt.isel.daw.pokerdice.repository.memory

import kotlinx.datetime.Instant
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.Token
import pt.isel.daw.pokerdice.domain.users.TokenValidationInfo
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.UsersRepository

@Repository
@Profile("in-memory")
open class MemUsersRepository(
    private val users: MutableList<User>,
    private val tokens: MutableList<Token>,
) : UsersRepository {
    private var userIdCounter = 0

    override fun storeUser(
        username: String,
        passwordValidation: PasswordValidationInfo,
    ): Int {
        val newUserId = ++userIdCounter
        val user =
            User(
                id = newUserId,
                username = username,
                passwordValidation = passwordValidation,
            )
        users.add(user)
        return newUserId
    }

    override fun getAll(): List<User> {
        return users.toList()
    }

    override fun getUserByUsername(username: String): User? = users.find { it.username == username }

    override fun getTokenByTokenValidationInfo(tokenValidationInfo: TokenValidationInfo): Pair<User, Token>? {
        val token = tokens.find { it.tokenValidationInfo.validationInfo == tokenValidationInfo.validationInfo }
        return token?.let {
            val user = users.find { user -> user.id == token.userId }
            user?.let { Pair(it, token) }
        }
    }

    override fun isUserStoredByUsername(username: String): Boolean = users.any { it.username == username }

    override fun createToken(
        token: Token,
        maxTokens: Int,
    ) {
        val userTokens =
            tokens
                .filter { it.userId == token.userId }
                .sortedByDescending { it.lastUsedAt }

        if (userTokens.size >= maxTokens) {
            val tokensToRemove =
                userTokens.takeLast(userTokens.size - maxTokens + 1)
            tokens.removeAll(tokensToRemove.toSet())
        }

        tokens.add(token)
    }

    override fun revokeUserTokens(userId: Int): Int {
        val userTokens = tokens.filter { it.userId == userId }
        userTokens.forEach { tokens.remove(it) }
        return userTokens.size
    }

    override fun updateTokenLastUsed(
        token: Token,
        now: Instant,
    ) {
        val existingTokenIndex =
            tokens.indexOfFirst {
                it.tokenValidationInfo.validationInfo == token.tokenValidationInfo.validationInfo &&
                        it.userId == token.userId
            }

        if (existingTokenIndex != -1) {
            val existingToken = tokens[existingTokenIndex]
            tokens[existingTokenIndex] =
                Token(
                    tokenValidationInfo = existingToken.tokenValidationInfo,
                    userId = existingToken.userId,
                    createdAt = existingToken.createdAt,
                    lastUsedAt = now,
                )
        }
    }

    override fun removeTokenByValidationInfo(tokenValidationInfo: TokenValidationInfo): Int {
        val token = tokens.find { it.tokenValidationInfo.validationInfo == tokenValidationInfo.validationInfo }
        return if (token != null) {
            tokens.remove(token)
            1
        } else {
            0
        }
    }

    override fun findById(userId: Int): User? = users.find { it.id == userId }
    override fun getUserStats(userId: Int): Map<String, String>? {
        TODO("Not yet implemented")
    }

    override fun clear() {
        users.clear()
    }
}
