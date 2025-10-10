package pt.isel.daw.pokerdice.repository

import pt.isel.daw.pokerdice.domain.games.Game
import java.util.UUID

interface GamesRepository {
    fun insert(game: Game)

    fun getById(id: UUID): Game?

    fun update(game: Game)
}
