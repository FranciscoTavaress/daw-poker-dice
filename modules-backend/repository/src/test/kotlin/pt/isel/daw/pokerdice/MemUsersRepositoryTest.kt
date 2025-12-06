package pt.isel.daw.pokerdice

import kotlinx.datetime.Instant
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.Token
import pt.isel.daw.pokerdice.domain.users.TokenValidationInfo
import pt.isel.daw.pokerdice.repository.memory.MemUsersRepository
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class MemUsersRepositoryTest {
    private lateinit var repo: MemUsersRepository

    @BeforeEach
    fun setup() {
        repo = MemUsersRepository(mutableListOf(), mutableListOf())
    }

    // --- TESTES PARA USERS ---

    @Test
    fun `storeUser stores and getUserByUsername returns the same user`() {
        val id = repo.storeUser("Alice", PasswordValidationInfo("hash123"))
        val user = repo.getUserByUsername("Alice")

        assertNotNull(user, "User should be stored and retrievable")
        assertEquals(id, user.id)
        assertEquals("Alice", user.username)
        assertEquals("hash123", user.passwordValidation.validationInfo)
    }

    @Test
    fun `isUserStoredByUsername returns true for existing user`() {
        repo.storeUser("Bob", PasswordValidationInfo("bob-hash"))
        assertTrue(repo.isUserStoredByUsername("Bob"))
        assertFalse(repo.isUserStoredByUsername("Charlie"))
    }

    @Test
    fun `getAll returns all stored users`() {
        repo.storeUser("U1", PasswordValidationInfo("a"))
        repo.storeUser("U2", PasswordValidationInfo("b"))
        val users = repo.getAll()
        assertEquals(2, users.size)
        assertTrue(users.any { it.username == "U1" })
        assertTrue(users.any { it.username == "U2" })
    }

    // --- TESTES PARA TOKENS ---

    @Test
    fun `createToken stores token and can be retrieved`() {
        val userId = repo.storeUser("Carol", PasswordValidationInfo("c"))
        val token =
            Token(
                tokenValidationInfo = TokenValidationInfo("t1"),
                userId = userId,
                createdAt = Instant.fromEpochMilliseconds(1000),
                lastUsedAt = Instant.fromEpochMilliseconds(2000),
            )
        repo.createToken(token, maxTokens = 3)

        val result = repo.getTokenByTokenValidationInfo(TokenValidationInfo("t1"))
        assertNotNull(result)
        val (user, foundToken) = result
        assertEquals(userId, user.id)
        assertEquals(token, foundToken)
    }

    @Test
    fun `createToken removes oldest when maxTokens exceeded`() {
        val userId = repo.storeUser("Dave", PasswordValidationInfo("d"))
        val baseTime = Instant.fromEpochMilliseconds(1000)
        val t1 = Token(TokenValidationInfo("t1"), userId, baseTime, baseTime)
        val t2 = Token(TokenValidationInfo("t2"), userId, baseTime, baseTime.plus(1000.milliseconds))
        val t3 = Token(TokenValidationInfo("t3"), userId, baseTime, baseTime.plus(2000.milliseconds))

        repo.createToken(t1, maxTokens = 2)
        repo.createToken(t2, maxTokens = 2)
        repo.createToken(t3, maxTokens = 2)

        assertNull(repo.getTokenByTokenValidationInfo(TokenValidationInfo("t1")), "Oldest token should be removed")
        assertNotNull(repo.getTokenByTokenValidationInfo(TokenValidationInfo("t2")))
        assertNotNull(repo.getTokenByTokenValidationInfo(TokenValidationInfo("t3")))
    }

    @Test
    fun `updateTokenLastUsed replaces token with newer timestamp`() {
        val userId = repo.storeUser("Eve", PasswordValidationInfo("e"))
        val info = TokenValidationInfo("tokenEve")
        val oldToken = Token(info, userId, Instant.fromEpochMilliseconds(0), Instant.fromEpochMilliseconds(100))
        repo.createToken(oldToken, maxTokens = 2)

        val updated = Token(info, userId, oldToken.createdAt, Instant.fromEpochMilliseconds(999))
        repo.updateTokenLastUsed(updated, updated.lastUsedAt)

        val result = repo.getTokenByTokenValidationInfo(info)
        assertNotNull(result)
        assertEquals(updated.lastUsedAt, result.second.lastUsedAt)
    }

    @Test
    fun `removeTokenByValidationInfo deletes token`() {
        val userId = repo.storeUser("Frank", PasswordValidationInfo("f"))
        val info = TokenValidationInfo("tF")
        val token = Token(info, userId, Instant.fromEpochMilliseconds(0), Instant.fromEpochMilliseconds(10))
        repo.createToken(token, maxTokens = 2)

        val removedCount = repo.removeTokenByValidationInfo(info)
        assertEquals(1, removedCount)
        assertNull(repo.getTokenByTokenValidationInfo(info))
    }

    @Test
    fun `clear removes all users`() {
        repo.storeUser("Gina", PasswordValidationInfo("g"))
        repo.storeUser("Hugo", PasswordValidationInfo("h"))
        repo.clear()
        assertTrue(repo.getAll().isEmpty())
    }
}
