package pt.isel.daw.pokerdice

import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.memory.MemLobbiesRepository
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MemLobbiesRepositoryTest {
    private lateinit var repo: MemLobbiesRepository
    private lateinit var users: MutableList<User>
    private lateinit var lobbies: MutableList<Lobby>

    @BeforeEach
    fun setup() {
        users = mutableListOf()
        lobbies = mutableListOf()
        repo = MemLobbiesRepository(lobbies, users, mutableListOf())
    }

    private fun addUser(
        id: Int,
        username: String,
    ): User {
        val user = User(id, username, PasswordValidationInfo("password123"))
        users.add(user)
        return user
    }

    // -------------------------------------------------------------------
    // TESTES
    // -------------------------------------------------------------------

    @Test
    fun `createLobby creates a new lobby with correct attributes`() {
        val host = addUser(1, "host1")
        val lobbyName = "Lobby_${UUID.randomUUID().toString().take(5)}"
        val lobbyId =
            repo.createLobby(
                name = lobbyName,
                description = "Test Description",
                host = host,
                expectedPlayers = 4,
                rounds = 3,
                initialBalance = 1000,
                ante = 10,
            )

        val createdLobby = repo.findLobbyByUUID(lobbyId)
        assertNotNull(createdLobby)
        assertEquals(lobbyName, createdLobby?.name?.value)
        assertEquals("Test Description", createdLobby?.description?.value)
        assertEquals(host, createdLobby?.host)
    }

    @Test
    fun `updateLobbyState updates the state of a lobby`() {
        val host = addUser(1, "host1")
        val lobbyId =
            repo.createLobby(
                name = "Lobby_${UUID.randomUUID().toString().take(5)}",
                description = "Test Description",
                host = host,
                expectedPlayers = 4,
                rounds = 3,
                initialBalance = 1000,
                ante = 10,
            )

        val initialLobby = repo.findLobbyByUUID(lobbyId)
        assertEquals(Lobby.LobbyState.WaitingForPlayers, initialLobby?.state)

        repo.updateLobbyState(lobbyId, Lobby.LobbyState.InMatch)

        val updatedLobby = repo.findLobbyByUUID(lobbyId)
        assertEquals(Lobby.LobbyState.InMatch, updatedLobby?.state)
    }

    @Test
    fun `findByName returns the correct lobby`() {
        val host = addUser(1, "host1")
        val lobbyName = "Lobby_${UUID.randomUUID().toString().take(5)}"
        val lobbyId =
            repo.createLobby(
                name = lobbyName,
                description = "Test Description",
                host = host,
                expectedPlayers = 4,
                rounds = 3,
                initialBalance = 1000,
                ante = 10,
            )

        val foundLobby = repo.findByName(lobbyName)
        assertNotNull(foundLobby)
        assertEquals(lobbyName, foundLobby?.name?.value)
        assertEquals(host, foundLobby?.host)
    }

    @Test
    fun `findByName returns null if lobby not found`() {
        val host = addUser(1, "host1")
        val foundLobby = repo.findByName("NonExistentLobby")
        assertNull(foundLobby)
    }

    @Test
    fun `isLobbyNameTaken returns true when name is taken`() {
        val host = addUser(1, "host1")
        val lobbyName = "Lobby_${UUID.randomUUID().toString().take(5)}"
        repo.createLobby(
            name = lobbyName,
            description = "Test Description",
            host = host,
            expectedPlayers = 4,
            rounds = 3,
            initialBalance = 1000,
            ante = 10,
        )

        assertTrue(repo.isLobbyNameTaken(lobbyName))
    }

    @Test
    fun `isLobbyNameTaken returns false when name is not taken`() {
        val result = repo.isLobbyNameTaken("NonExistentLobby")
        assertFalse(result)
    }

    @Test
    fun `findLobbyByUUID returns the correct lobby by UUID`() {
        val host = addUser(1, "host1")
        val lobbyId =
            repo.createLobby(
                name = "Lobby_${UUID.randomUUID().toString().take(5)}",
                description = "Test Description",
                host = host,
                expectedPlayers = 4,
                rounds = 3,
                initialBalance = 1000,
                ante = 10,
            )

        val foundLobby = repo.findLobbyByUUID(lobbyId)
        assertNotNull(foundLobby)
        assertEquals(lobbyId, foundLobby?.id)
    }

//    @Test
//    fun `findAll returns all lobbies sorted by creation date`() {
//        val host1 = addUser(1, "host1")
//        val host2 = addUser(2, "host2")
//
//        val lobby1Id =
//            repo.createLobby(
//                name = "Lobby1",
//                description = "Test Description 1",
//                host = host1,
//                expectedPlayers = 4,
//                rounds = 3,
//                initialBalance = 1000,
//                ante = 10,
//            )
//
//        val lobby2Id =
//            repo.createLobby(
//                name = "Lobby2",
//                description = "Test Description 2",
//                host = host2,
//                expectedPlayers = 4,
//                rounds = 3,
//                initialBalance = 1000,
//                ante = 10,
//            )
//
//        val lobbies = repo.findAll()
//        assertEquals(2, lobbies.size)
//        assertEquals("Lobby1", lobbies.first().name.value)
//        assertEquals("Lobby2", lobbies.last().name.value)
//    }

    @Test
    fun `clear removes all lobbies and users`() {
        val host = addUser(1, "host1")
        repo.createLobby(
            name = "Lobby_${UUID.randomUUID().toString().take(5)}",
            description = "Test Description",
            host = host,
            expectedPlayers = 4,
            rounds = 3,
            initialBalance = 1000,
            ante = 10,
        )

        assertTrue(lobbies.isNotEmpty())
        assertTrue(users.isNotEmpty())

        repo.clear()

        assertTrue(lobbies.isEmpty())
        assertTrue(users.isEmpty())
    }
}
