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
import pt.isel.daw.pokerdice.repository.game.BootstrapRepository
import pt.isel.daw.pokerdice.repository.game.InvitationRepository
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import pt.isel.daw.pokerdice.repository.game.MatchPlayersRepository
import pt.isel.daw.pokerdice.repository.game.MatchRepository
import pt.isel.daw.pokerdice.repository.game.PlayerHandsRepository
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import pt.isel.daw.pokerdice.repository.game.RoundsRepository
import pt.isel.daw.pokerdice.repository.game.UsersRepository
import pt.isel.daw.pokerdice.repository.memory.MemBootstrapRepository
import pt.isel.daw.pokerdice.repository.memory.MemInvitationRepository
import pt.isel.daw.pokerdice.repository.memory.MemLobbiesRepository
import pt.isel.daw.pokerdice.repository.memory.MemMatchPlayersRepository
import pt.isel.daw.pokerdice.repository.memory.MemMatchRepository
import pt.isel.daw.pokerdice.repository.memory.MemPlayerHandsRepository
import pt.isel.daw.pokerdice.repository.memory.MemPlayersRepository
import pt.isel.daw.pokerdice.repository.memory.MemRoundsRepository
import pt.isel.daw.pokerdice.repository.memory.MemUsersRepository

class MemTransaction() : Transaction {
    private val sharedUsers: MutableList<User> = mutableListOf()
    private val sharedTokens: MutableList<Token> = mutableListOf()
    private val sharedInvitation: MutableList<Invitation> = mutableListOf()
    private val sharedBootstrap: MutableList<Bootstrap> = mutableListOf()
    private val sharedLobbies: MutableList<Lobby> = mutableListOf()
    private val sharedMatch: MutableList<Match> = mutableListOf()
    private val sharedPlayers: MutableList<Player> = mutableListOf()
    private val sharedRounds: MutableList<Round> = mutableListOf()
    private val sharedPlayersHand: MutableList<PlayerHand> = mutableListOf()
    private val sharedMatchPlayers: MutableList<MatchPlayers> = mutableListOf()

    override val usersRepository: UsersRepository = MemUsersRepository(sharedUsers, sharedTokens)
    override val lobbiesRepository: LobbiesRepository = MemLobbiesRepository(sharedLobbies, sharedUsers, sharedPlayers)
    override val matchRepository: MatchRepository = MemMatchRepository(sharedMatch)
    override val playersRepository: PlayersRepository = MemPlayersRepository(sharedPlayers, sharedMatchPlayers)
    override val roundsRepository: RoundsRepository = MemRoundsRepository(sharedRounds, sharedPlayers, sharedUsers, sharedPlayersHand)
    override val playersHandsRepository: PlayerHandsRepository = MemPlayerHandsRepository(sharedPlayersHand)
    override val matchPlayersRepository: MatchPlayersRepository = MemMatchPlayersRepository(sharedMatchPlayers, sharedPlayers)
    //override val invitationRepository: InvitationRepository = MemInvitationRepository(sharedInvitation)
    //override val bootstrapRepository: BootstrapRepository = MemBootstrapRepository(sharedBootstrap)

    override fun rollback() {
        sharedUsers.clear()
        sharedTokens.clear()
        sharedLobbies.clear()
        sharedMatch.clear()
        sharedPlayers.clear()
        sharedRounds.clear()
        sharedPlayersHand.clear()
        sharedMatchPlayers.clear()
        //invitationRepository.clear()
        //bootstrapRepository.clear()
    }
}
