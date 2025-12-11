package pt.isel.daw.pokerdice.services.game

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.springframework.stereotype.Service
import pt.isel.daw.pokerdice.domain.users.Token
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.domain.users.UsersDomain
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.services.errors.UserError
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.time.Duration
import java.util.*
import kotlin.time.toKotlinDuration

data class TokenExternalInfo(
    val tokenValue: String,
    val tokenExpiration: Instant,
)

typealias CreateAdminResult = Either<UserError, Int>

typealias CreateUserResult = Either<UserError, Int>

typealias TokenResult = Either<UserError, TokenExternalInfo>

typealias LogoutResult = Either<UserError, Unit>

typealias NewInviteResult = Either<UserError, String>

typealias GetUserResult = Either<UserError, User>

@Service
open class UserService(
    private val transactionManager: TransactionManager,
    private val usersDomain: UsersDomain,
    private val clock: Clock,
) {

    fun createAdministrator(
        username: String,
        password: String
    ): CreateAdminResult {
        if (!usersDomain.isSafePassword(password)) {
            return failure(UserError.InsecurePassword)
        }
        val passwordValidationInfo = usersDomain.createPasswordValidationInformation(password)

        return transactionManager.run {
            val usersRepository = usersRepository

            if (usersRepository.isUserStoredByUsername(username)) {
                failure(UserError.UserAlreadyExists)
            } else {

                val id = usersRepository.storeUser(username, passwordValidationInfo)
                success(id)
            }
        }
    }

    fun createUser(
        username: String,
        password: String,
        invitationCode: String
    ): CreateUserResult {
        if (!usersDomain.isSafePassword(password)) {
            return failure(UserError.InsecurePassword)
        }
        val passwordValidationInfo = usersDomain.createPasswordValidationInformation(password)

        return transactionManager.run {
            val usersRepository = usersRepository
            val invitationRepository = invitationRepository

            if (usersRepository.isUserStoredByUsername(username)) {
                failure(UserError.UserAlreadyExists)
            } else {
                val invitation = invitationRepository.getValidInvitationByCode(invitationCode)
                if (invitation == null) {
                    failure(UserError.InvalidInvitationCode)
                } else if (invitation.usedBy != null) {
                    failure(UserError.InvitationCodeAlreadyUsed)
                } else if (invitation.expiresAt < clock.now().toEpochMilliseconds()) {
                    failure(UserError.InvitationCodeExpired)
                } else {
                    val id = usersRepository.storeUser(username, passwordValidationInfo)
                    invitationRepository.markInvitationAsUsed(invitationCode, id)
                    success(id)
                }
            }
        }
    }

    fun createToken(
        username: String,
        password: String,
    ): TokenResult {
        if (username.isBlank() || password.isBlank()) {
            return failure(UserError.UserOrPasswordAreInvalid)
        }

        return transactionManager.run {
            val usersRepository = usersRepository
            val user: User = usersRepository.getUserByUsername(username)
                ?: return@run failure(UserError.UserOrPasswordAreInvalid)

            if (!usersDomain.validatePassword(password, user.passwordValidation)) {
                return@run failure(UserError.UserOrPasswordAreInvalid)
            }

            val tokenValue = usersDomain.generateTokenValue()
            val now = clock.now()
            val newToken = Token(
                usersDomain.createTokenValidationInformation(tokenValue),
                user.id,
                createdAt = now,
                lastUsedAt = now,
            )

            usersRepository.createToken(newToken, usersDomain.maxNumberOfTokensPerUser)
            success(
                TokenExternalInfo(
                    tokenValue,
                    usersDomain.getTokenExpiration(newToken),
                )
            )
        }
    }

    fun logout(
        user: User
    ): LogoutResult {
        return transactionManager.run {
            val usersRepository = usersRepository
            val tokensRevoked = usersRepository.revokeUserTokens(user.id)
            if (tokensRevoked > 0) success(Unit) else failure(UserError.TokenNotFound)
        }
    }

    fun newInvite(
        user: User
    ): NewInviteResult {
        return transactionManager.run {
            val invitationRepository = invitationRepository

            // Use default expiration (e.g., 7 days)
            val expiresInHours = 168L // 7 days
            val invitationCode = usersDomain.generateTokenValue()
            val expiresAt = clock.now().plus(Duration.ofHours(expiresInHours).toKotlinDuration())

            invitationRepository.storeInvitation(
                code = invitationCode,
                createdBy = user.id,
                expiresAt = expiresAt
            )

            success(invitationCode)
        }
    }

    fun getUserById(
        id: Int
    ): GetUserResult {
        return transactionManager.run {
            val usersRepository = usersRepository
            val user = usersRepository.findById(id)
            (if (user != null) {
                success(user)
            } else {
                failure(UserError.UserNotFound)
            }) as GetUserResult
        }
    }

    fun getAllUsers(): List<User> {
        return transactionManager.run {
            usersRepository.getAll()
        }
    }

    fun getUserByToken(token: String): User? {
        if (!usersDomain.canBeToken(token)) {
            return null
        }
        return transactionManager.run {
            val usersRepository = usersRepository
            val tokenValidationInfo = usersDomain.createTokenValidationInformation(token)
            val userAndToken = usersRepository.getTokenByTokenValidationInfo(tokenValidationInfo)
            if (userAndToken != null && usersDomain.isTokenTimeValid(clock, userAndToken.second)) {
                usersRepository.updateTokenLastUsed(userAndToken.second, clock.now())
                userAndToken.first
            } else {
                null
            }
        }
    }

    fun getPlayerStatusId(user: User): Pair<UUID,UUID?>? =
        transactionManager.run{
            playersRepository.findActiveGameInfoByUserId(user.id)
        }

    fun getPlayerStats(user:User): Map<String, String> =
        transactionManager.run{
            usersRepository.getUserStats(user.id) ?: emptyMap()
        }

    fun revokeToken(token: String): Boolean {
        val tokenValidationInfo = usersDomain.createTokenValidationInformation(token)
        return transactionManager.run {
            usersRepository.removeTokenByValidationInfo(tokenValidationInfo)
            true
        }
    }
}
