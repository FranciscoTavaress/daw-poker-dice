//package pt.isel.daw.pokerdice.services.game
//
//import kotlinx.datetime.Clock
//import kotlinx.datetime.Instant
//import org.springframework.stereotype.Service
//import pt.isel.daw.pokerdice.domain.users.Token
//import pt.isel.daw.pokerdice.domain.users.User
//import pt.isel.daw.pokerdice.domain.users.UsersDomain
//import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
//import pt.isel.daw.pokerdice.utils.Either
//import pt.isel.daw.pokerdice.utils.failure
//import pt.isel.daw.pokerdice.utils.success
////
////data class TokenExternalInfo(
////    val tokenValue: String,
////    val tokenExpiration: Instant,
////)
//
//sealed class UserCreationError {
//    data object UserAlreadyExists : UserCreationError()
//
//    data object InsecurePassword : UserCreationError()
//}
//typealias UserCreationResult = Either<UserCreationError, Int>
//
//sealed class TokenCreationError {
//    data object UserOrPasswordAreInvalid : TokenCreationError()
//}
//typealias TokenCreationResult = Either<TokenCreationError, TokenExternalInfo>
//
//@Service
//open class UsersService(
//    private val transactionManager: TransactionManager,
//    private val usersDomain: UsersDomain,
//    private val clock: Clock,
//) {
//    fun createUser(
//        username: String,
//        password: String,
//    ): UserCreationResult {
//        println("User Service: Create User: Start Domain Check")
//        if (!usersDomain.isSafePassword(password)) {
//            return failure(UserCreationError.InsecurePassword)
//        }
//        val passwordValidationInfo = usersDomain.createPasswordValidationInformation(password)
//
//        println("User Service: Create User: End Domain Check")
//
//        return transactionManager.run {
//            println("User Service: Create User: Start Transaction")
//            val usersRepository = usersRepository
//            if (usersRepository.isUserStoredByUsername(username)) {
//                println("User Service: Create User: End with failure Transaction")
//                failure(UserCreationError.UserAlreadyExists)
//            } else {
//                val id = usersRepository.storeUser(username, passwordValidationInfo)
//                println("User Service: Create User: End with Success Transaction")
//                success(id)
//            }
//        }
//    }
//
//    fun createToken(
//        username: String,
//        password: String,
//    ): TokenCreationResult {
//        if (username.isBlank() || password.isBlank()) {
//            failure(TokenCreationError.UserOrPasswordAreInvalid)
//        }
//        return transactionManager.run {
//            val usersRepository = usersRepository
//            val user: User =
//                usersRepository.getUserByUsername(username)
//                    ?: return@run failure(TokenCreationError.UserOrPasswordAreInvalid)
//            if (!usersDomain.validatePassword(password, user.passwordValidation)) {
//                if (!usersDomain.validatePassword(password, user.passwordValidation)) {
//                    return@run failure(TokenCreationError.UserOrPasswordAreInvalid)
//                }
//            }
//            val tokenValue = usersDomain.generateTokenValue()
//            val now = clock.now()
//            val newToken =
//                Token(
//                    usersDomain.createTokenValidationInformation(tokenValue),
//                    user.id,
//                    createdAt = now,
//                    lastUsedAt = now,
//                )
//            usersRepository.createToken(newToken, usersDomain.maxNumberOfTokensPerUser)
//            Either.Right(
//                TokenExternalInfo(
//                    tokenValue,
//                    usersDomain.getTokenExpiration(newToken),
//                ),
//            )
//        }
//    }
//
//    fun getUserByToken(token: String): User? {
//        if (!usersDomain.canBeToken(token)) {
//            return null
//        }
//        return transactionManager.run {
//            val usersRepository = usersRepository
//            val tokenValidationInfo = usersDomain.createTokenValidationInformation(token)
//            val userAndToken = usersRepository.getTokenByTokenValidationInfo(tokenValidationInfo)
//            if (userAndToken != null && usersDomain.isTokenTimeValid(clock, userAndToken.second)) {
//                usersRepository.updateTokenLastUsed(userAndToken.second, clock.now())
//                userAndToken.first
//            } else {
//                null
//            }
//        }
//    }
//
//    fun revokeToken(token: String): Boolean {
//        val tokenValidationInfo = usersDomain.createTokenValidationInformation(token)
//        return transactionManager.run {
//            it.usersRepository.removeTokenByValidationInfo(tokenValidationInfo)
//            true
//        }
//    }
//
//    fun getAll(): List<User> {
//        return transactionManager.run {
//            it.usersRepository.getAll()
//        }
//    }
//}
