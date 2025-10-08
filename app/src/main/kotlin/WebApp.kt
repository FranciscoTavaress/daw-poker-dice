package pt.isel.app

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.Jdbi
import org.postgresql.ds.PGSimpleDataSource
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import pt.isel.domain.token.Sha256TokenEncoder
import pt.isel.domain.user.UsersDomainConfig
import pt.isel.http.AuthenticatedUserArgumentResolver
import pt.isel.http.AuthenticationInterceptor
import pt.isel.repo.jdbi.RepositoryLobbyJdbi
import pt.isel.repo.jdbi.RepositoryUserJdbi
import pt.isel.repo.jdbi.configureWithAppRequirements
import pt.isel.repo.mem.RepositoryLobbyInMem
import pt.isel.repo.mem.RepositoryUserInMem
import java.time.Clock
import java.time.Duration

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

@SpringBootApplication(scanBasePackages = ["pt.isel"])
class WebApp()  {
//    private val handle: Handle = TODO()

    @Bean
    fun passwordEncoder() = BCryptPasswordEncoder()

    @Bean
    fun tokenEncoder() = Sha256TokenEncoder()

    @Bean
    fun clock(): Clock = Clock.systemUTC()

    @Bean
    fun repositoryUserInMem() = RepositoryUserInMem()

    @Bean
    fun usersDomainConfig() =
        UsersDomainConfig(
            tokenSizeInBytes = 256 / 8,
            tokenTtl = Duration.ofHours(24),
            tokenRollingTtl = Duration.ofHours(1),
            maxTokensPerUser = 3,
        )

    // Em WebAppKt ou uma classe @Configuration
    @Bean
    fun repositoryLobbyInMem() = RepositoryLobbyInMem()

//    @Bean
//    fun repositoryLobbyJdbi() = RepositoryLobbyJdbi(handle)

//    @Bean
//    fun repositoryUserJdbi() = RepositoryUserJdbi(handle)

    @Bean
    fun jdbi() =
        Jdbi
            .create(
                PGSimpleDataSource().apply {
                    setURL(Environment.getDbUrl())
                },
            ).configureWithAppRequirements()
}

fun main() {
    runApplication<WebApp>()
}
