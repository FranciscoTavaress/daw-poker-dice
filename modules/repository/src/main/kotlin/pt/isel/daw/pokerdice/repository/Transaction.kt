package pt.isel.daw.pokerdice.repository

interface Transaction {
    val usersRepository: UsersRepository

    val gamesRepository: GamesRepository

    // other repository types
    fun rollback()
}
