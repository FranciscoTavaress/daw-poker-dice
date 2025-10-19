package pt.isel.daw.pokerdice

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.general.Name
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.repository.memory.MemLobbiesRepository
import java.util.*

class MemLobbiesRepositoryTests {

    private lateinit var repo: MemLobbiesRepository
    private lateinit var host: User

    @BeforeEach
    fun setup() {
        repo = MemLobbiesRepository()
        host = User(
            id = 1,
            username = "Martim",
            passwordValidation = PasswordValidationInfo("Sporting")
        )
    }

    @Test
    fun `createLobby should create a lobby and return its id`() {
        val lobbyId = repo.createLobby(
            name = "LobbySCP",
            description = "Alvalade",
            host = host,
            expectedPlayers = 4,
            rounds = 3,
            initialBalance = 1000,
            ante = 50
        )

        val lobby = repo.findLobbyByUUID(lobbyId)
        assertNotNull(lobby)
        assertEquals("LobbySCP", lobby!!.name.value)
        assertEquals("Alvalade", lobby.description.value)
        assertEquals(Lobby.LobbyState.WaitingForPlayers, lobby.state)
        assertEquals(1, lobby.host.id)
    }

    @Test
    fun `createLobby should throw when name already exists`() {
        repo.createLobby    (
            name = "Porto",
            description = "Descr",
            host = host,
            expectedPlayers = 4,
            rounds = 3,
            initialBalance = 1000,
            ante = 50
        )
        val ex = assertThrows(IllegalArgumentException::class.java) {
            repo.createLobby(
                name = "Porto",
                description = "Oitwo",
                host = host,
                expectedPlayers = 2,
                rounds = 1,
                initialBalance = 500,
                ante = 20
            )
        }
        assertEquals("Lobby name 'Porto' is already taken", ex.message)
    }

    @Test
    fun `findByName should return lobby when it exists`() {
        repo.createLobby("Cincoviolinos", "Alvalade", host, 4, 3, 1000, 50)

        val lobby = repo.findByName("Cincoviolinos")
        assertNotNull(lobby)
        assertEquals("Cincoviolinos", lobby!!.name.value)
    }

    @Test
    fun `findByName should return null when lobby does not exist`() {
        val lobby = repo.findByName("Não")
        assertNull(lobby)
    }

    @Test
    fun `isLobbyNameTaken should return true when name is used`() {
        repo.createLobby("Pote", "Trincão", host, 4, 3, 1000, 50)
        assertTrue(repo.isLobbyNameTaken("Pote"))
    }


    @Test
    fun `updateLobbyState should change the state of a lobby`() {
        val id = repo.createLobby("ToUpdate", "Descr", host, 4, 3, 1000, 50)

        repo.updateLobbyState(id, "started")

        val lobby = repo.findLobbyByUUID(id)
        assertEquals(Lobby.LobbyState.InMatch, lobby!!.state)
    }

    @Test
    fun `updateLobbyState should throw when lobby does not exist`() {
        val fakeId = UUID.randomUUID()
        val ex = assertThrows(NoSuchElementException::class.java) {
            repo.updateLobbyState(fakeId, "waiting")
        }
        assertTrue(ex.message!!.contains("Lobby with id"))
    }

    @Test
    fun `findAll should return all created lobbies`() {
        repo.createLobby("SportingS", "Descr", host, 4, 3, 1000, 50)
        repo.createLobby("SportingC", "Descr", host, 4, 3, 1000, 50)
        repo.createLobby("SportingP", "Descr", host, 4, 3, 1000, 50)

        val all = repo.findAll()
        assertEquals(3, all.size)
        assertTrue(all.any { it.name == Name("SportingS") })
        assertTrue(all.any { it.name == Name("SportingC") })
        assertTrue(all.any { it.name == Name("SportingP") })
    }
}
