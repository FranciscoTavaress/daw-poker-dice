package pt.isel

import kotlinx.datetime.Instant
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.KotlinPlugin
import org.jdbi.v3.postgres.PostgresPlugin
import pt.isel.daw.pokerdice.domain.game.*
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.TokenValidationInfo
import pt.isel.mapper.*

fun Jdbi.configureWithAppRequirements(): Jdbi {
    installPlugin(KotlinPlugin())
    installPlugin(PostgresPlugin())

    registerColumnMapper(PasswordValidationInfo::class.java, PasswordValidationInfoMapper())
    registerColumnMapper(TokenValidationInfo::class.java, TokenValidationInfoMapper())
    // registerColumnMapper(BoardMapper())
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