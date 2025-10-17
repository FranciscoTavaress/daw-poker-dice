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
@Profile("In-Memory")
class MemUsersRepository(): UsersRepository {
    override fun storeUser(
        username: String,
        passwordValidation: PasswordValidationInfo
    ): Int {
        TODO("Not yet implemented")
    }

    override fun getUserByUsername(username: String): User? {
        TODO("Not yet implemented")
    }

    override fun getTokenByTokenValidationInfo(tokenValidationInfo: TokenValidationInfo): Pair<User, Token>? {
        TODO("Not yet implemented")
    }

    override fun isUserStoredByUsername(username: String): Boolean {
        TODO("Not yet implemented")
    }

    override fun createToken(token: Token, maxTokens: Int) {
        TODO("Not yet implemented")
    }

    override fun updateTokenLastUsed(token: Token, now: Instant) {
        TODO("Not yet implemented")
    }

    override fun removeTokenByValidationInfo(tokenValidationInfo: TokenValidationInfo): Int {
        TODO("Not yet implemented")
    }
}