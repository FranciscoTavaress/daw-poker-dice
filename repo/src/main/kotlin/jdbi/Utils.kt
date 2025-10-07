package pt.isel.repo.jdbi

import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.KotlinPlugin
import org.jdbi.v3.core.mapper.reflect.ConstructorMapper
import org.jdbi.v3.postgres.PostgresPlugin
import pt.isel.domain.user.User
import pt.isel.repo.mapper.InstantMapper
import java.time.Instant

fun Jdbi.configureWithAppRequirements(): Jdbi {
    installPlugin(KotlinPlugin())
    installPlugin(PostgresPlugin())
    registerRowMapper(ConstructorMapper.factory(User::class.java))
    registerColumnMapper(Instant::class.java, InstantMapper())
    return this
}
