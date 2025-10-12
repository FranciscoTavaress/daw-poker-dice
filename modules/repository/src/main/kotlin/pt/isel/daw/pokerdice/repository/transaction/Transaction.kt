package pt.isel.daw.pokerdice.repository.transaction

import pt.isel.daw.pokerdice.repository.GamesRepository
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import pt.isel.daw.pokerdice.repository.game.MatchRepository
import pt.isel.daw.pokerdice.repository.game.PlayerRepository
import pt.isel.daw.pokerdice.repository.game.UsersRepository

interface Transaction {


    val gamesRepository: GamesRepository//remover no fim


    val usersRepository: UsersRepository

    val lobbiesRepository: LobbiesRepository

    val matchRepository: MatchRepository

    val playerRepository: PlayerRepository


    // other repository types
    fun rollback()
}
