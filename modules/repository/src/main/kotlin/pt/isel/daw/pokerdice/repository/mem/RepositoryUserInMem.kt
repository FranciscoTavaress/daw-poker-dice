package pt.isel.daw.pokerdice.repository.mem

import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.Token
import pt.isel.daw.pokerdice.domain.users.TokenValidationInfo
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.UsersRepository


class RepositoryUserInMem : UsersRepository {
    private val users = mutableListOf<User>()
    private val tokens = mutableListOf<Token>()

    override fun storeUser(
        username: String,
        passwordValidation: PasswordValidationInfo,
    ): Int
        {
            val user = User(users.size, username, passwordValidation).also { users.add(it) }
            return user.id
        }

    override fun getUserByUsername(username: String): User? {
        return users.firstOrNull { it.username == username }
    }

    override fun getTokenByTokenValidationInfo(tokenValidationInfo: TokenValidationInfo): Pair<User, Token>? =
        tokens.firstOrNull { it.tokenValidationInfo == tokenValidationInfo }?.let {
            val user = findById(it.userId)
            requireNotNull(user)
            user to it
        }

    override fun isUserStoredByUsername(username: String): Boolean {
        return users.any { it.username.equals(username, ignoreCase = true) }
    }

    override fun createToken(
        token: Token,
        maxTokens: Int,
    ) {
        val nrOfTokens = tokens.count { it.userId == token.userId }

        // Remove the oldest token if we have achieved the maximum number of tokens
        if (nrOfTokens >= maxTokens) {
            tokens
                .filter { it.userId == token.userId }
                .minByOrNull { it.lastUsedAt }!!
                .also { tk -> tokens.removeIf { it.tokenValidationInfo == tk.tokenValidationInfo } }
        }
        tokens.add(token)
    }

    override fun updateTokenLastUsed(token: Token, now: kotlinx.datetime.Instant) {
        tokens.removeIf { it.tokenValidationInfo == token.tokenValidationInfo }
        tokens.add(token)
    }

    override fun removeTokenByValidationInfo(tokenValidationInfo: TokenValidationInfo): Int {
        val count = tokens.count { it.tokenValidationInfo == tokenValidationInfo }
        tokens.removeAll { it.tokenValidationInfo == tokenValidationInfo }
        return count
    }

     private fun findById(id: Int): User? = users.firstOrNull { it.id == id }

}