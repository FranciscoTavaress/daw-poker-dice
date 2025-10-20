package pt.isel.daw.pokerdice

import kotlinx.datetime.Clock
import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.Jdbi
import org.postgresql.ds.PGSimpleDataSource
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.context.annotation.Profile
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.web.context.annotation.RequestScope
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import pt.isel.daw.pokerdice.domain.game.Bootstrap
import pt.isel.daw.pokerdice.domain.game.Invitation
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.domain.users.Sha256TokenEncoder
import pt.isel.daw.pokerdice.domain.users.Token
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.domain.users.UsersDomainConfig
import pt.isel.daw.pokerdice.http.pipeline.AuthenticatedUserArgumentResolver
import pt.isel.daw.pokerdice.http.pipeline.AuthenticationInterceptor
import pt.isel.daw.pokerdice.repository.jdbi.configureWithAppRequirements
import pt.isel.daw.pokerdice.repository.jdbi.transaction.JdbiTransaction
import pt.isel.daw.pokerdice.repository.transaction.MemTransaction
import pt.isel.daw.pokerdice.repository.transaction.Transaction
import kotlin.time.Duration.Companion.hours

@SpringBootApplication
class PokerDiceApplication {
    @Bean
    fun jdbi() =
        Jdbi.create(
            PGSimpleDataSource().apply {
                setURL("jdbc:postgresql://localhost:5432/db?user=dbuser&password=changeit") // Environment.getDbUrl())
            },
        ).configureWithAppRequirements()

    @Bean
    fun passwordEncoder() = BCryptPasswordEncoder()

    @Bean
    fun tokenEncoder() = Sha256TokenEncoder()

    @Bean
    fun clock() = Clock.System

    @Bean
    fun usersDomainConfig() =
        UsersDomainConfig(
            tokenSizeInBytes = 256 / 8,
            tokenTtl = 24.hours,
            tokenRollingTtl = 1.hours,
            maxTokensPerUser = 3,
        )

    @Bean
    @Profile("Jdbi")
    fun jdbiTransaction(jdbi: Jdbi): Transaction = JdbiTransaction(jdbi.open(), jdbi)

    // ------------------------IN MEMORY ----------------------------------//
    @Bean
    @Profile("In-Memory")
    open fun sharedUsers(): MutableList<User> = mutableListOf()

    @Bean
    @Profile("In-Memory")
    open fun sharedTokens(): MutableList<Token> = mutableListOf()

    @Bean
    @Profile("In-Memory")
    open fun sharedInvitation(): MutableList<Invitation> = mutableListOf()

    @Bean
    @Profile("In-Memory")
    open fun sharedBootstrap(): MutableList<Bootstrap> = mutableListOf()

    @Bean
    @Profile("In-Memory")
    open fun sharedLobbies(): MutableList<Lobby> = mutableListOf()

    @Bean
    @Profile("In-Memory")
    open fun sharedMatches(): MutableList<Match> = mutableListOf()

    @Bean
    @Profile("In-Memory")
    open fun sharedPlayers(): MutableList<Player> = mutableListOf()

    @Bean
    @Profile("In-Memory")
    open fun sharedRounds(): MutableList<Round> = mutableListOf()

    @Bean
    @Profile("In-Memory")
    open fun sharedPlayersHand(): MutableList<PlayerHand> = mutableListOf()

    @Bean
    @Profile("In-Memory")
    open fun sharedMatchPlayers(): MutableList<MatchPlayers> = mutableListOf()

    @Bean
    @Profile("In-Memory")
    @Primary
    fun memTransaction(
        sharedUsers: MutableList<User>,
        sharedTokens: MutableList<Token>,
        sharedInvitation: MutableList<Invitation>,
        sharedBootstrap: MutableList<Bootstrap>,
        sharedLobbies: MutableList<Lobby>,
        sharedMatch: MutableList<Match>,
        sharedPlayers: MutableList<Player>,
        sharedRounds: MutableList<Round>,
        sharedPlayersHand: MutableList<PlayerHand>,
        sharedMatchPlayers: MutableList<MatchPlayers>,
    ): Transaction =
        MemTransaction(
            sharedUsers,
            sharedTokens,
            sharedInvitation,
            sharedBootstrap,
            sharedLobbies,
            sharedMatch,
            sharedPlayers,
            sharedRounds,
            sharedPlayersHand,
            sharedMatchPlayers,
        )
}

@Configuration
class PipelineConfigurer(
    val authenticationInterceptor: AuthenticationInterceptor,
    val authenticatedUserArgumentResolver: AuthenticatedUserArgumentResolver,
) : WebMvcConfigurer {
    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(authenticationInterceptor)
    }

    override fun addArgumentResolvers(resolvers: MutableList<HandlerMethodArgumentResolver>) {
        resolvers.add(authenticatedUserArgumentResolver)
    }
}

private val logger = LoggerFactory.getLogger("main")

fun main(args: Array<String>) {
    logger.info("Starting app")
    runApplication<PokerDiceApplication>(*args)
}
