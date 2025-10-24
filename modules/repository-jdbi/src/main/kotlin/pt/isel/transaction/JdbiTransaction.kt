package pt.isel.transaction

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.Jdbi
import pt.isel.JdbiBootsStrapRepository
import pt.isel.JdbiInvitationRepository
import pt.isel.JdbiLobbiesRepository
import pt.isel.JdbiMatchPlayersRepository
import pt.isel.JdbiMatchRepository
import pt.isel.JdbiPlayerHandsRepository
import pt.isel.JdbiPlayersRepository
import pt.isel.JdbiRoundsRepository
import pt.isel.JdbiUsersRepository
import pt.isel.daw.pokerdice.repository.game.BootstrapRepository
import pt.isel.daw.pokerdice.repository.game.InvitationRepository
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import pt.isel.daw.pokerdice.repository.game.MatchPlayersRepository
import pt.isel.daw.pokerdice.repository.game.MatchRepository
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import pt.isel.daw.pokerdice.repository.game.RoundsRepository
import pt.isel.daw.pokerdice.repository.game.UsersRepository
import pt.isel.daw.pokerdice.repository.transaction.Transaction

class JdbiTransaction(
    private val handle: Handle,
    private val jdbi: Jdbi,
) : Transaction {
    override val usersRepository: UsersRepository = JdbiUsersRepository(handle)
    override val lobbiesRepository: LobbiesRepository = JdbiLobbiesRepository(handle)
    override val matchRepository: MatchRepository = JdbiMatchRepository(handle)
    override val playersRepository: PlayersRepository = JdbiPlayersRepository(handle)
    override val matchPlayersRepository: MatchPlayersRepository = JdbiMatchPlayersRepository(handle)
    override val roundsRepository: RoundsRepository = JdbiRoundsRepository(handle)
    override val playersHandsRepository = JdbiPlayerHandsRepository(handle)
    override val invitationRepository: InvitationRepository = JdbiInvitationRepository(jdbi)
    override val bootstrapRepository: BootstrapRepository = JdbiBootsStrapRepository(jdbi)

    override fun rollback() {
        handle.rollback()
    }
}
