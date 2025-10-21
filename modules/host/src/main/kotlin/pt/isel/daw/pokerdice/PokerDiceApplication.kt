package pt.isel.daw.pokerdice

import kotlinx.datetime.Clock
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.context.annotation.Profile
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import pt.isel.daw.pokerdice.domain.users.Sha256TokenEncoder
import pt.isel.daw.pokerdice.domain.users.UsersDomainConfig
import pt.isel.daw.pokerdice.http.pipeline.AuthenticatedUserArgumentResolver
import pt.isel.daw.pokerdice.http.pipeline.AuthenticationInterceptor
import pt.isel.daw.pokerdice.repository.transaction.MemTransaction
import pt.isel.daw.pokerdice.repository.transaction.MemTransactionManager
import pt.isel.daw.pokerdice.repository.transaction.Transaction
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import kotlin.time.Duration.Companion.hours

@SpringBootApplication
class PokerDiceApplication {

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
    fun transaction() : Transaction = MemTransaction()

    @Bean
    @Profile("In-Memory")
    @Primary
    fun memTransaction(t : Transaction): TransactionManager = MemTransactionManager(t)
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
