package pt.isel.daw.pokerdice

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.domain.users.UsersDomain
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.services.errors.LobbyError
import pt.isel.daw.pokerdice.services.game.LobbiesService
import pt.isel.daw.pokerdice.utils.Either
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.fail

@SpringJUnitConfig(TestConfig::class)
class LobbiesServiceTest {
    @Autowired
    private lateinit var trxManager: TransactionManager

    @Autowired
    private lateinit var usersDomain: UsersDomain

    @Autowired
    private lateinit var lobbiesService: LobbiesService

    private lateinit var host: User
    private lateinit var guest: User
    private lateinit var lobbyId: UUID
    private lateinit var lobbyName: String

    private fun unwrapRight(result: Either<*, *>): Any? =
        when (result) {
            is Either.Right -> result.value
            is Either.Left -> fail("Esperava sucesso mas obtive erro: ${result.value}")
        }

    companion object {
        private var lobbyCounter = 0
    }

    @BeforeEach
    fun setup() {
        trxManager.run { tx ->
            val usersRepo = tx.usersRepository
            val passInfo1 = usersDomain.createPasswordValidationInformation("pw")
            val passInfo2 = usersDomain.createPasswordValidationInformation("pw")

            val id1 = usersRepo.storeUser("Host", passInfo1)
            val id2 = usersRepo.storeUser("Guest", passInfo2)

            host = User(id1, "Host", passInfo1)
            guest = User(id2, "Guest", passInfo2)
        }

        lobbyCounter++
        lobbyName = "Lobby$lobbyCounter"
        val uniqueName = "Lobby$lobbyName"

        val result =
            lobbiesService.createLobby(
                name = uniqueName,
                description = "Teste",
                host = host,
                expectedPlayers = 2,
                rounds = 3,
                initialBalance = 100,
                ante = 10,
            )
        lobbyId = unwrapRight(result) as UUID
    }

    // ---------- CREATE LOBBY ----------

    @Test
    fun `createLobby should succeed for valid input`() {
        val result =
            lobbiesService.createLobby(
                name = "OutroLobby",
                description = "Teste2",
                host = guest,
                expectedPlayers = 2,
                rounds = 3,
                initialBalance = 100,
                ante = 10,
            )
        assertIs<Either.Right<*>>(result)
    }

    @Test
    fun `createLobby should fail if user is already in a lobby`() {
        val result =
            lobbiesService.createLobby(
                name = "Duplicado",
                description = "Erro esperado",
                host = host,
                expectedPlayers = 2,
                rounds = 3,
                initialBalance = 100,
                ante = 10,
            )
        assertIs<Either.Left<*>>(result)
        assertEquals(LobbyError.UserAlreadyInLobby, result.value)
    }

    @Test
    fun `createLobby should fail if expectedPlayers is invalid`() {
        val result =
            lobbiesService.createLobby(
                name = "MinPlayersErro",
                description = "Erro",
                host = guest,
                expectedPlayers = 1,
                rounds = 3,
                initialBalance = 100,
                ante = 10,
            )
        assertIs<Either.Left<*>>(result)
        assertEquals(LobbyError.InvalidExpectedPlayers, result.value)
    }

    // ---------- JOIN LOBBY ----------

    @Test
    fun `join should succeed if lobby is waiting and user not in another lobby`() {
        val result = lobbiesService.join(lobbyId, guest)
        assertIs<Either.Right<*>>(result)
        assertEquals(lobbyId, (result as Either.Right).value)
    }

    @Test
    fun `join should fail if user is already in another lobby`() {
        lobbiesService.createLobby(
            "LobbyExtra",
            "Descr",
            guest,
            2,
            3,
            100,
            10,
        )
        val result = lobbiesService.join(lobbyId, guest)
        assertIs<Either.Left<*>>(result)
        assertEquals(LobbyError.UserAlreadyInLobby, result.value)
    }

    @Test
    fun `join should fail if lobby does not exist`() {
        val fakeId = UUID.randomUUID()
        val result = lobbiesService.join(fakeId, guest)
        assertIs<Either.Left<*>>(result)
        assertEquals(LobbyError.LobbyNotFound, result.value)
    }

    // ---------- LEAVE LOBBY ----------

    @Test
    fun `leaveLobby should succeed when user leaves lobby`() {
        val joinResult = lobbiesService.join(lobbyId, guest)
        unwrapRight(joinResult)

        val leaveResult = lobbiesService.leaveLobby(lobbyId, guest)
        assertIs<Either.Right<*>>(leaveResult)
        assertEquals(lobbyId, (leaveResult as Either.Right).value)
    }

    @Test
    fun `leaveLobby should fail if user not in lobby`() {
        val result = lobbiesService.leaveLobby(lobbyId, User(999, "Fake", usersDomain.createPasswordValidationInformation("pw")))
        assertIs<Either.Left<*>>(result)
        assertEquals(LobbyError.UserIsNotInLobby, result.value)
    }

    @Test
    fun `leaveLobby should close lobby if host leaves`() {
        val leaveResult = lobbiesService.leaveLobby(lobbyId, host)
        assertIs<Either.Right<*>>(leaveResult)
    }

    @Test
    fun `leaveLobby should fail if lobby does not exist`() {
        val fakeId = UUID.randomUUID()
        val result = lobbiesService.leaveLobby(fakeId, guest)
        assertIs<Either.Left<*>>(result)
        assertEquals(LobbyError.LobbyNotFound, result.value)
    }

    // ---------- GET ALL ----------
    @Test
    fun `getAll should return list of lobbies`() {
        val all = lobbiesService.getAll()
        println(">> Lobbies retornados: ${all.map { it.name.toString() }}")
        assertTrue(all.isNotEmpty())
        assertTrue(all.any { it.id == lobbyId }) // ✅ mais robusto
    }
}
