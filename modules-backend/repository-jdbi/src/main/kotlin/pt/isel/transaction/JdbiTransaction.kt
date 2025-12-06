package pt.isel.transaction

import org.jdbi.v3.core.Handle
import pt.isel.*
import pt.isel.daw.pokerdice.repository.game.*
import pt.isel.daw.pokerdice.repository.transaction.Transaction

class JdbiTransaction(
    private val handle: Handle
) : Transaction {
    override val usersRepository: UsersRepository = JdbiUsersRepository(handle)
    override val lobbiesRepository: LobbiesRepository = JdbiLobbiesRepository(handle)
    override val matchRepository: MatchRepository = JdbiMatchRepository(handle)
    override val playersRepository: PlayersRepository = JdbiPlayersRepository(handle)
    override val matchPlayersRepository: MatchPlayersRepository = JdbiMatchPlayersRepository(handle)
    override val roundsRepository: RoundsRepository = JdbiRoundsRepository(handle)
    override val playersHandsRepository = JdbiPlayerHandsRepository(handle)
    override val invitationRepository: InvitationRepository = JdbiInvitationRepository(handle)


    override fun rollback() {
        handle.rollback()
    }
}
