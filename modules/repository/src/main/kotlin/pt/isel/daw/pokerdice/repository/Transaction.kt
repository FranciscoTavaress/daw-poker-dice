package pt.isel.daw.pokerdice.repository

interface Transaction {
    val usersRepository: UsersRepository

    val lobbiesRepository: LobbiesRepository

    val matchRepository: MatchRepository

    val gamesRepository: GamesRepository


    // other repository types
    fun rollback()
}
