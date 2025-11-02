package pt.isel

import kotlinx.datetime.Instant
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.KotlinPlugin
import org.jdbi.v3.postgres.PostgresPlugin
import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import pt.isel.daw.pokerdice.domain.game.Invitation
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.LobbyPlayersInfo
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.domain.game.MatchPlayer
import pt.isel.daw.pokerdice.domain.game.MatchPlayerTurn
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.domain.game.RoundPlayersInfo
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.TokenValidationInfo
import pt.isel.mapper.ActivePlayerMatchMapper
import pt.isel.mapper.InstantMapper
import pt.isel.mapper.InvitationMapper
import pt.isel.mapper.LobbyMapper
import pt.isel.mapper.MatchMapper
import pt.isel.mapper.MatchPlayerMapper
import pt.isel.mapper.MatchPlayerTurnMapper
import pt.isel.mapper.PasswordValidationInfoMapper
import pt.isel.mapper.PlayerHandInfoMapper
import pt.isel.mapper.PlayerHandMapper
import pt.isel.mapper.PlayerInfoMapper
import pt.isel.mapper.PlayerMapper
import pt.isel.mapper.RoundMapper
import pt.isel.mapper.TokenValidationInfoMapper

fun Jdbi.configureWithAppRequirements(): Jdbi {
    installPlugin(KotlinPlugin())
    installPlugin(PostgresPlugin())

    registerColumnMapper(PasswordValidationInfo::class.java, PasswordValidationInfoMapper())
    registerColumnMapper(TokenValidationInfo::class.java, TokenValidationInfoMapper())
    // registerColumnMapper(BoardMapper())
    registerColumnMapper(Instant::class.java, InstantMapper())

    registerRowMapper(Lobby::class.java, LobbyMapper())
    registerRowMapper(Invitation::class.java, InvitationMapper())
    registerRowMapper(Match::class.java, MatchMapper())
    registerRowMapper(Player::class.java, PlayerMapper())
    registerRowMapper(PlayerHand::class.java, PlayerHandMapper())
    registerRowMapper(Round::class.java, RoundMapper())
    registerRowMapper(MatchPlayerTurn::class.java, MatchPlayerTurnMapper())
    registerRowMapper(MatchPlayer::class.java, MatchPlayerMapper())
    registerRowMapper(ActivePlayerMatch::class.java, ActivePlayerMatchMapper())
    registerRowMapper(LobbyPlayersInfo.PlayerInfo::class.java, PlayerInfoMapper())
    registerRowMapper(RoundPlayersInfo.PlayerHandInfo::class.java, PlayerHandInfoMapper())

    return this
}
