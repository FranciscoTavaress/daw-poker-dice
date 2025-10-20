package pt.isel.daw.pokerdice.repository.transaction

import pt.isel.daw.pokerdice.repository.game.BootstrapRepository
import pt.isel.daw.pokerdice.repository.game.InvitationRepository
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import pt.isel.daw.pokerdice.repository.game.MatchPlayersRepository
import pt.isel.daw.pokerdice.repository.game.MatchRepository
import pt.isel.daw.pokerdice.repository.game.PlayerHandsRepository
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import pt.isel.daw.pokerdice.repository.game.RoundsRepository
import pt.isel.daw.pokerdice.repository.game.UsersRepository

interface Transaction {
    val usersRepository: UsersRepository

    val lobbiesRepository: LobbiesRepository

    val matchRepository: MatchRepository

    val playersRepository: PlayersRepository

    val roundsRepository: RoundsRepository

    val playersHandsRepository: PlayerHandsRepository

    val matchPlayersRepository: MatchPlayersRepository

    val invitationRepository: InvitationRepository

    val bootstrapRepository: BootstrapRepository

    // other repository types
    fun rollback()
}
