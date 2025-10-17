package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.repository.game.MatchPlayersRepository
import java.util.*

@Repository
@Profile("In-Memory")
class MemMatchPlayersRepository(): MatchPlayersRepository {
    override fun getActiveMatchPlayers(matchId: UUID): Array<MatchPlayers>? {
        TODO("Not yet implemented")
    }

    override fun deactivatePlayer(playerId: Int, matchId: UUID) {
        TODO("Not yet implemented")
    }
}