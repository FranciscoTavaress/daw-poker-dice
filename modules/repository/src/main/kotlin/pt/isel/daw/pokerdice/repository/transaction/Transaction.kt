package pt.isel.daw.pokerdice.repository.transaction


import pt.isel.daw.pokerdice.repository.game.*

interface Transaction {
    val usersRepository: UsersRepository

    val lobbiesRepository: LobbiesRepository

    val matchRepository: MatchRepository

    val playersRepository: PlayersRepository

    val roundsRepository : RoundsRepository

    val playersHandsRepository : PlayerHandsRepository

    val matchPlayersRepository: MatchPlayersRepository

    // other repository types
    fun rollback()
}