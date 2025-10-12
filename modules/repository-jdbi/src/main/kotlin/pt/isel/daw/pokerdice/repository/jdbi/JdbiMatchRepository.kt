package pt.isel.daw.pokerdice.repository.jdbi

import org.jdbi.v3.core.Handle
import pt.isel.daw.pokerdice.domain.sketch.Match
import pt.isel.daw.pokerdice.repository.game.MatchRepository

class JdbiMatchRepository(
    private val handle: Handle
): MatchRepository {
    override fun findById(id: Int): Match? {
        TODO("Not yet implemented")
    }

    override fun findAll(): List<Match> {
        TODO("Not yet implemented")
    }

    override fun save(entity: Match) {
        TODO("Not yet implemented")
    }

    override fun deleteById(id: Int) {
        TODO("Not yet implemented")
    }

    override fun clear() {
        TODO("Not yet implemented")
    }
}