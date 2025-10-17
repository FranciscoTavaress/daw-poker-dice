package pt.isel.daw.pokerdice.repository.transaction

import pt.isel.daw.pokerdice.repository.game.*
import pt.isel.daw.pokerdice.repository.memory.*

class MemTransaction() : Transaction {
    override val usersRepository: UsersRepository = MemUsersRepository()
    override val lobbiesRepository: LobbiesRepository = MemLobbiesRepository()
    override val matchRepository: MatchRepository = MemMatchRepository()
    override val playersRepository: PlayersRepository = MemPlayersRepository()
    override val roundsRepository: RoundsRepository = MemRoundsRepository()
    override val playersHandsRepository: PlayerHandsRepository = MemPlayerHandsRepository()
    override val matchPlayersRepository: MatchPlayersRepository = MemMatchPlayersRepository()
    override fun rollback() {
        TODO("Not yet implemented")
    }
}