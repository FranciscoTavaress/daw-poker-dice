package pt.isel.daw.pokerdice

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import pt.isel.daw.pokerdice.services.game.TokenCreationError
import pt.isel.daw.pokerdice.services.game.TokenExternalInfo
import pt.isel.daw.pokerdice.services.game.UsersService
import pt.isel.daw.pokerdice.utils.Either
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@SpringJUnitConfig(TestConfig::class)
class UsersServiceTest {
    @Autowired
    private lateinit var service: UsersService

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder

    @Test
    fun `createUser stores user and encodes password`() {
        val result = service.createUser("Martim", "sporting123")

        if (result is Either.Right) {
            val userId = result.value
            val user = service.getAll().find { it.id == userId }
            assertNotNull(user, "User should be found")
            assertEquals("Martim", user.username)
            assertTrue(passwordEncoder.matches("sporting123", user.passwordValidation.validationInfo))
        } else {
            throw AssertionError("Expected success but got failure: $result")
        }
    }

    @Test
    fun `createToken returns token for valid credentials`() {
        service.createUser("Xico", "russos123")
        val result = service.createToken("Xico", "russos123")
        if (result is Either.Right) {
            val tokenInfo = result.value
            assertTrue(tokenInfo.tokenValue.isNotEmpty())
        } else {
            throw AssertionError("Expected success but got failure: $result")
        }
    }

    @Test
    fun `getUserByToken returns user for valid token`() {
        val user = service.createUser("Radesh", "govind123")
        if (user is Either.Right<*>) {
            val tokenInfo = service.createToken("Radesh", "govind123")
            if (tokenInfo is Either.Right<*>) {
                val token = tokenInfo.value as TokenExternalInfo
                val found = service.getUserByToken(token.tokenValue)
                assertNotNull(found)
                assertEquals(user.value, found.id)
            } else {
                throw AssertionError("Expected success but got failure: $tokenInfo")
            }
        } else {
            throw AssertionError("Expected success but got failure: $user")
        }
    }

    @Test
    fun `revokeToken removes token`() {
        service.createUser("Alexandre", "tavares123")
        val tokenInfo = service.createToken("Alexandre", "tavares123")

        if (tokenInfo is Either.Right<*>) {
            val token = tokenInfo.value as TokenExternalInfo
            val revoked = service.revokeToken(token.tokenValue)
            assertTrue(revoked)

            // Verifica se o token revogado não retorna um usuário
            val found = service.getUserByToken(token.tokenValue)
            assertNull(found)
        } else {
            throw AssertionError("Expected success but got failure: $tokenInfo")
        }
    }

    @Test
    fun `createToken throws for invalid password`() {
        service.createUser("Guilherme", "coutinho123")
        val result = service.createToken("Guilherme", "wrongpw")

        if (result is Either.Left<*>) {
            assertIs<TokenCreationError.UserOrPasswordAreInvalid>(result.value)
        } else {
            throw AssertionError("Expected failure but got success: $result")
        }
    }

    @Test
    fun `createToken throws for non-existent username`() {
        val result = service.createToken("Andre", "nunes123")
        if (result is Either.Left<*>) {
            assertIs<TokenCreationError.UserOrPasswordAreInvalid>(result.value)
        } else {
            throw AssertionError("Expected failure but got success: $result")
        }
    }

    @Test
    fun `getUserByToken returns null for invalid token`() {
        val result = service.getUserByToken("invalidtoken")
        assertNull(result)
    }
}
