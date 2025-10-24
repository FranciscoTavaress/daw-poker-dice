package pt.isel.daw.pokerdice

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.repository.memory.MemMatchPlayersRepository
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MemMatchPlayersRepositoryTest {
    private lateinit var repo: MemMatchPlayersRepository
    private lateinit var matchPlayers: MutableList<MatchPlayers>
    private lateinit var players: MutableList<Player>

    private val matchId = UUID.randomUUID()
    private val lobbyId = UUID.randomUUID()

    @BeforeEach
    fun setup() {
        matchPlayers = mutableListOf()
        players = mutableListOf()
        repo = MemMatchPlayersRepository(matchPlayers, players)
    }

    private fun addPlayer(
        id: Int,
        userId: Int,
        lobbyId: UUID,
        createdAt: Long = System.currentTimeMillis(),
    ): Player {
        val player =
            Player(
                id = id,
                userId = userId,
                lobbyId = lobbyId,
                state = Player.PlayerState.WaitingInLobby,
                gameState = Player.GameState.WaitingForRound,
                balance = 100,
                createdAt = createdAt,
                updatedAt = createdAt,
            )
        players.add(player)
        return player
    }

    private fun addMatchPlayer(
        matchId: UUID,
        playerId: Int,
        seat: Int,
        isActive: Boolean = true,
    ): MatchPlayers {
        val mp = MatchPlayers(matchId, playerId, seat, isActive)
        matchPlayers.add(mp)
        return mp
    }

    // -------------------------------------------------------------------
    // TESTES
    // -------------------------------------------------------------------

    @Test
    fun `getActiveMatchPlayers returns only active and sorted by seat`() {
        addMatchPlayer(matchId, 1, seat = 2, isActive = true)
        addMatchPlayer(matchId, 2, seat = 1, isActive = false)
        addMatchPlayer(matchId, 3, seat = 0, isActive = true)

        val result = repo.getActiveMatchPlayers(matchId)
        assertNotNull(result)
        assertEquals(listOf(3, 1), result.map { it.playerId }) // seat 0, depois 2
    }

    @Test
    fun `getActiveMatchPlayers returns null when none active`() {
        addMatchPlayer(matchId, 1, seat = 0, isActive = false)
        val result = repo.getActiveMatchPlayers(matchId)
        assertNull(result)
    }

    @Test
    fun `deactivatePlayers sets isActive false only for given players`() {
        val mp1 = addMatchPlayer(matchId, 1, 0, true)
        val mp2 = addMatchPlayer(matchId, 2, 1, true)

        repo.deactivatePlayers(matchId, listOf(1))
        val updated = matchPlayers.find { it.playerId == 1 }!!
        val unchanged = matchPlayers.find { it.playerId == 2 }!!

        assertFalse(updated.isActive)
        assertTrue(unchanged.isActive)
    }

    @Test
    fun `getMatchPlayers returns MatchPlayerTurn with correct states`() {
        val p1 = addPlayer(1, 10, lobbyId)
        val p2 = addPlayer(2, 11, lobbyId)
        addMatchPlayer(matchId, p1.id, seat = 0, isActive = true)
        addMatchPlayer(matchId, p2.id, seat = 1, isActive = false)

        val turns = repo.getMatchPlayers(matchId)
        assertEquals(2, turns.size)

        val first = turns.first()
        assertEquals(p1.id, first.playerId)
        assertEquals(0, first.seat)
        assertTrue(first.isActive)
        assertEquals(Player.GameState.WaitingForRound, first.gameState)

        val second = turns.last()
        assertFalse(second.isActive)
    }

    @Test
    fun `getMatchPlayers assigns default WaitingForRound if player missing`() {
        addMatchPlayer(matchId, 999, seat = 0, isActive = true) // player inexistente
        val result = repo.getMatchPlayers(matchId)
        assertEquals(1, result.size)
        assertEquals(Player.GameState.WaitingForRound, result.first().gameState)
    }

    @Test
    fun `fillPlayersSeat clears old seats and assigns new by order`() {
        val hostId = 100

        // adiciona 3 jogadores no lobby
        val pHost = addPlayer(1, hostId, lobbyId, createdAt = 10)
        val p2 = addPlayer(2, 200, lobbyId, createdAt = 20)
        val p3 = addPlayer(3, 300, lobbyId, createdAt = 30)

        // adiciona entradas antigas (devem ser removidas)
        addMatchPlayer(matchId, 99, seat = 9, isActive = true)

        val count = repo.fillPlayersSeat(matchId, lobbyId, hostId)

        assertEquals(3, count)
        assertEquals(3, matchPlayers.size)

        // ordem esperada: host primeiro, depois restantes por createdAt
        assertEquals(listOf(pHost.id, p2.id, p3.id), matchPlayers.sortedBy { it.seatNumber }.map { it.playerId })
    }

    @Test
    fun `fillPlayersSeat replaces previous entries for the same match`() {
        val hostId = 5
        addPlayer(1, hostId, lobbyId)
        addPlayer(2, 2, lobbyId)
        addMatchPlayer(matchId, 99, seat = 9, isActive = true)

        repo.fillPlayersSeat(matchId, lobbyId, hostId)
        assertEquals(2, matchPlayers.size)
        assertTrue(matchPlayers.none { it.playerId == 99 })
    }

    @Test
    fun `clear removes all matchPlayers and players`() {
        addPlayer(1, 10, lobbyId)
        addMatchPlayer(matchId, 1, seat = 0)

        assertTrue(matchPlayers.isNotEmpty())
        assertTrue(players.isNotEmpty())

        repo.clear()

        assertTrue(matchPlayers.isEmpty())
        assertTrue(players.isEmpty())
    }
}
