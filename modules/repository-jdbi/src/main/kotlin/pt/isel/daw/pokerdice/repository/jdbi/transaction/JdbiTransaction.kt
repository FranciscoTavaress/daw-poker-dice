package pt.isel.daw.pokerdice.repository.jdbi.transaction

import org.jdbi.v3.core.Handle
import pt.isel.daw.pokerdice.repository.GamesRepository
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import pt.isel.daw.pokerdice.repository.game.MatchRepository
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import pt.isel.daw.pokerdice.repository.transaction.Transaction
import pt.isel.daw.pokerdice.repository.game.UsersRepository
import pt.isel.daw.pokerdice.repository.jdbi.JdbiGamesRepository
import pt.isel.daw.pokerdice.repository.jdbi.JdbiLobbiesRepository
import pt.isel.daw.pokerdice.repository.jdbi.JdbiMatchRepository
import pt.isel.daw.pokerdice.repository.jdbi.JdbiPlayersRepository
import pt.isel.daw.pokerdice.repository.jdbi.JdbiUsersRepository

class JdbiTransaction(
    private val handle: Handle
) : Transaction {
    override val usersRepository: UsersRepository = JdbiUsersRepository(handle)
    override val gamesRepository: GamesRepository = JdbiGamesRepository(handle)


    override val lobbiesRepository: LobbiesRepository = JdbiLobbiesRepository(handle)
    override val matchRepository: MatchRepository= JdbiMatchRepository(handle)
    override val playersRepository: PlayersRepository = JdbiPlayersRepository(handle)

    override fun rollback() {
        handle.rollback()
    }
}
