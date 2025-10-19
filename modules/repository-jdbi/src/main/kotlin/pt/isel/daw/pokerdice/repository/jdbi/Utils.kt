package pt.isel.daw.pokerdice.repository.jdbi

import kotlinx.datetime.Instant
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.KotlinPlugin
import org.jdbi.v3.postgres.PostgresPlugin
import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.domain.game.MatchPlayerTurn
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.TokenValidationInfo
import pt.isel.daw.pokerdice.repository.jdbi.mappers.ActivePlayerMatchMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.BoardMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.InstantMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.LobbyMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.MatchMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.MatchPlayerTurnMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.PasswordValidationInfoMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.PlayerHandMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.PlayerMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.RoundMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.TokenValidationInfoMapper

fun Jdbi.configureWithAppRequirements(): Jdbi {
    installPlugin(KotlinPlugin())
    installPlugin(PostgresPlugin())

    registerColumnMapper(PasswordValidationInfo::class.java, PasswordValidationInfoMapper())
    registerColumnMapper(TokenValidationInfo::class.java, TokenValidationInfoMapper())
    registerColumnMapper(BoardMapper())
    registerColumnMapper(Instant::class.java, InstantMapper())

    registerRowMapper(Lobby::class.java, LobbyMapper())
    registerRowMapper(Match::class.java, MatchMapper())
    registerRowMapper(Player::class.java, PlayerMapper())
    registerRowMapper(PlayerHand::class.java, PlayerHandMapper())
    registerRowMapper(Round::class.java, RoundMapper())
    registerRowMapper(MatchPlayerTurn::class.java, MatchPlayerTurnMapper())
    registerRowMapper(ActivePlayerMatch::class.java, ActivePlayerMatchMapper())

    return this
}
