package pt.isel.daw.pokerdice.repository.jdbi.transaction

import org.jdbi.v3.core.Handle
import pt.isel.daw.pokerdice.repository.game.*
import pt.isel.daw.pokerdice.repository.transaction.Transaction
import pt.isel.daw.pokerdice.repository.jdbi.JdbiLobbiesRepository
import pt.isel.daw.pokerdice.repository.jdbi.JdbiMatchRepository
import pt.isel.daw.pokerdice.repository.jdbi.JdbiPlayerHandsRepository
import pt.isel.daw.pokerdice.repository.jdbi.JdbiPlayersRepository
import pt.isel.daw.pokerdice.repository.jdbi.JdbiRoundsRepository
import pt.isel.daw.pokerdice.repository.jdbi.JdbiUsersRepository

class JdbiTransaction(
    private val handle: Handle, /*override val playersHandsRepository: PlayersHandsRepository*/
) : Transaction {
    override val usersRepository: UsersRepository = JdbiUsersRepository(handle)
    override val lobbiesRepository: LobbiesRepository = JdbiLobbiesRepository(handle)
    override val matchRepository: MatchRepository= JdbiMatchRepository(handle)
    override val playersRepository: PlayersRepository = JdbiPlayersRepository(handle)
    override val roundsRepository: RoundsRepository = JdbiRoundsRepository(handle)
    override val playersHandsRepository = JdbiPlayerHandsRepository(handle)

    override fun rollback() {
        handle.rollback()
    }
}
