package pt.isel.daw.pokerdice

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.repository.memory.MemMatchRepository
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MemMatchRepositoryTest {
    private lateinit var repo: MemMatchRepository
    private lateinit var matches: MutableList<Match>
    private lateinit var lobbyId: UUID

    @BeforeEach
    fun setup() {
        matches = mutableListOf()
        repo = MemMatchRepository(matches)
        lobbyId = UUID.randomUUID()
    }

    @Test
    fun `createMatch adds new match with correct values`() {
        val matchId = repo.createMatch(lobbyId, totalRounds = 3, ante = 100, currentRound = null, turnPlayerId = null)

        assertEquals(1, matches.size)
        val created = matches.first()
        assertEquals(matchId, created.id)
        assertEquals(lobbyId, created.lobbyId)
        assertEquals(Match.MatchStatus.Started, created.status)
        assertEquals(3, created.totalRounds)
        assertEquals(100, created.ante)
        assertNull(created.currentRound)
        assertNull(created.turnPlayerId)
        assertNull(created.winner)
    }

    @Test
    fun `findMatchByUUID returns correct match`() {
        val matchId = repo.createMatch(lobbyId, 5, 50, null, null)
        val found = repo.findMatchByUUID(matchId)
        assertNotNull(found)
        assertEquals(matchId, found.id)
        assertEquals(5, found.totalRounds)
    }

    @Test
    fun `updateMatchOnStartRound updates currentRound and turnPlayerId`() {
        val matchId = repo.createMatch(lobbyId, 5, 50, null, null)
        repo.updateMatchOnStartRound(matchId, currentRound = 2, turnPlayerId = 7)

        val updated = repo.findMatchByUUID(matchId)
        assertNotNull(updated)
        assertEquals(2, updated.currentRound)
        assertEquals(7, updated.turnPlayerId)
        assertEquals(Match.MatchStatus.Started, updated.status)
    }

    @Test
    fun `updateMatchOnStartRound does not affect completed matches`() {
        val matchId = repo.createMatch(lobbyId, 5, 50, null, null)
        repo.finishMatch(matchId, winnerId = 1)
        repo.updateMatchOnStartRound(matchId, currentRound = 99, turnPlayerId = 42)

        val match = repo.findMatchByUUID(matchId)
        assertNotNull(match)
        assertEquals(Match.MatchStatus.Completed, match.status)
        assertNull(match.currentRound)
        assertNull(match.turnPlayerId)
    }

    @Test
    fun `updateTurn changes turnPlayerId`() {
        val matchId = repo.createMatch(lobbyId, 3, 10, null, null)
        repo.updateTurn(matchId, nextPlayerId = 9)

        val updated = repo.findMatchByUUID(matchId)
        assertNotNull(updated)
        assertEquals(9, updated.turnPlayerId)
    }

    @Test
    fun `clearTurn removes turnPlayerId`() {
        val matchId = repo.createMatch(lobbyId, 3, 10, currentRound = 1, turnPlayerId = 5)
        repo.clearTurn(matchId)

        val cleared = repo.findMatchByUUID(matchId)
        assertNotNull(cleared)
        assertNull(cleared.turnPlayerId)
    }

    @Test
    fun `finishMatch marks match as completed and sets winner`() {
        val matchId = repo.createMatch(lobbyId, 4, 25, currentRound = 2, turnPlayerId = 10)
        repo.finishMatch(matchId, winnerId = 99)

        val finished = repo.findMatchByUUID(matchId)
        assertNotNull(finished)
        assertEquals(Match.MatchStatus.Completed, finished.status)
        assertEquals(99, finished.winner)
        assertNull(finished.turnPlayerId)
        assertNull(finished.currentRound)
    }

    @Test
    fun `findActiveByLobby returns only started matches`() {
        val activeLobby = UUID.randomUUID()
        val inactiveLobby = UUID.randomUUID()

        val activeId = repo.createMatch(activeLobby, 3, 10, null, null)
        val inactiveId = repo.createMatch(inactiveLobby, 3, 10, null, null)
        repo.finishMatch(inactiveId, 1)

        val found = repo.findActiveByLobby(activeLobby)
        assertNotNull(found)
        assertEquals(activeId, found.id)

        val notFound = repo.findActiveByLobby(inactiveLobby)
        assertNull(notFound)
    }

    @Test
    fun `clear removes all matches`() {
        repo.createMatch(lobbyId, 5, 100, null, null)
        assertTrue(matches.isNotEmpty())

        repo.clear()
        assertTrue(matches.isEmpty())
    }

    @Test
    fun `findMatchByUUID returns null for unknown id`() {
        repo.createMatch(lobbyId, 2, 50, null, null)
        val notFound = repo.findMatchByUUID(UUID.randomUUID())
        assertNull(notFound)
    }
}
