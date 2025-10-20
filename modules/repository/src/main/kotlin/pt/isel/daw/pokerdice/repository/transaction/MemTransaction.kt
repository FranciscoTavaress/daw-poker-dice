package pt.isel.daw.pokerdice.repository.transaction

import pt.isel.daw.pokerdice.domain.game.Bootstrap
import pt.isel.daw.pokerdice.domain.game.Invitation
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.domain.users.Token
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.*
import pt.isel.daw.pokerdice.repository.memory.*

class MemTransaction(
    private val sharedUsers: MutableList<User>,
    private val sharedTokens: MutableList<Token>,
    private val sharedInvitation: MutableList<Invitation>,
    private val sharedBootstrap: MutableList<Bootstrap>,
    private val sharedLobbies: MutableList<Lobby>,
    private val sharedMatch: MutableList<Match>,
    private val sharedPlayers: MutableList<Player>,
    private val sharedRounds: MutableList<Round>,
    private val sharedPlayersHand: MutableList<PlayerHand>,
    private val sharedMatchPlayers: MutableList<MatchPlayers>,
) : Transaction {
    override val usersRepository: UsersRepository = MemUsersRepository(sharedUsers, sharedTokens)
    override val lobbiesRepository: LobbiesRepository = MemLobbiesRepository(sharedLobbies)
    override val matchRepository: MatchRepository = MemMatchRepository(sharedMatch)
    override val playersRepository: PlayersRepository = MemPlayersRepository(sharedPlayers)
    override val roundsRepository: RoundsRepository = MemRoundsRepository(sharedRounds)
    override val playersHandsRepository: PlayerHandsRepository = MemPlayerHandsRepository(sharedPlayersHand)
    override val matchPlayersRepository: MatchPlayersRepository = MemMatchPlayersRepository(sharedMatchPlayers, sharedPlayers)
    override val invitationRepository: InvitationRepository = MemInvitationRepository(sharedInvitation)
    override val bootstrapRepository: BootstrapRepository = MemBootstrapRepository(sharedBootstrap)

    override fun rollback() {
        sharedUsers.clear()
        sharedTokens.clear()
        sharedLobbies.clear()
        sharedMatch.clear()
        sharedPlayers.clear()
        sharedRounds.clear()
        sharedPlayersHand.clear()
        sharedMatchPlayers.clear()
        invitationRepository.clear()
        bootstrapRepository.clear()
    }
}
