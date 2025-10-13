package pt.isel.daw.pokerdice.repository.transaction

import pt.isel.daw.pokerdice.repository.GamesRepository
import pt.isel.daw.pokerdice.repository.game.*

interface Transaction {

    val gamesRepository: GamesRepository // to remove

    val usersRepository: UsersRepository

    val lobbiesRepository: LobbiesRepository

    val matchRepository: MatchRepository

    val playersRepository: PlayersRepository

    val playersHandsRepository : PlayersHandsRepository


    // other repository types
    fun rollback()
}
