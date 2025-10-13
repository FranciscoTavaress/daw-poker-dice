package pt.isel.daw.pokerdice.repository.jdbi

import kotlinx.datetime.Instant
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.KotlinPlugin
import org.jdbi.v3.postgres.PostgresPlugin
import pt.isel.daw.pokerdice.domain.general.Description
import pt.isel.daw.pokerdice.domain.general.Name
import pt.isel.daw.pokerdice.domain.sketch.Lobby
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.TokenValidationInfo
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.jdbi.mappers.BoardMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.InstantMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.LobbyMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.PasswordValidationInfoMapper
import pt.isel.daw.pokerdice.repository.jdbi.mappers.TokenValidationInfoMapper

fun Jdbi.configureWithAppRequirements(): Jdbi {
    installPlugin(KotlinPlugin())
    installPlugin(PostgresPlugin())

    registerColumnMapper(PasswordValidationInfo::class.java, PasswordValidationInfoMapper())
    registerColumnMapper(TokenValidationInfo::class.java, TokenValidationInfoMapper())
    registerColumnMapper(BoardMapper())
    registerColumnMapper(Instant::class.java, InstantMapper())

    registerRowMapper(Lobby::class.java, LobbyMapper())

    return this
}
