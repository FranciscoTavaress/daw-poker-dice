package pt.isel.daw.pokerdice.repository.jdbi.transaction

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.Jdbi
import pt.isel.daw.pokerdice.repository.game.*
import pt.isel.daw.pokerdice.repository.jdbi.*
import pt.isel.daw.pokerdice.repository.transaction.Transaction

class JdbiTransaction(
    private val handle: Handle,
    private val jdbi: Jdbi
) : Transaction {
    override val usersRepository: UsersRepository = JdbiUsersRepository(handle)
    override val lobbiesRepository: LobbiesRepository = JdbiLobbiesRepository(handle)
    override val matchRepository: MatchRepository = JdbiMatchRepository(handle)
    override val playersRepository: PlayersRepository = JdbiPlayersRepository(handle)
    override val matchPlayersRepository: MatchPlayersRepository = JdbiMatchPlayersRepository(handle)
    override val roundsRepository: RoundsRepository = JdbiRoundsRepository(handle)
    override val playersHandsRepository = JdbiPlayerHandsRepository(handle)
    override val invitationRepository: InvitationRepository = JdbiInvitationRepository(jdbi)
    override val bootstrapRepository: BootstrapRepository = JdbiBootstrapRepository(jdbi)

    override fun rollback() {
        handle.rollback()
    }
}
