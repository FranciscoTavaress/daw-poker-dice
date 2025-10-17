package pt.isel.daw.pokerdice.repository.jdbi

import org.jdbi.v3.core.Handle
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.repository.game.MatchPlayersRepository
import java.util.UUID

@Repository
@Profile("Jdbi")
class JdbiMatchPlayersRepository(
    private val handle: Handle
): MatchPlayersRepository {
    override fun getActiveMatchPlayers(matchId: UUID): Array<MatchPlayers>? {
        TODO("Not yet implemented")
    }

    override fun deactivatePlayer(playerId: Int, matchId: UUID) {
        TODO("Not yet implemented")
    }
}