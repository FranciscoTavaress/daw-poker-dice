package pt.isel.daw.pokerdice

import kotlinx.datetime.Clock
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import pt.isel.daw.pokerdice.domain.users.Sha256TokenEncoder
import pt.isel.daw.pokerdice.domain.users.UsersDomainConfig
import pt.isel.daw.pokerdice.repository.transaction.MemTransaction
import pt.isel.daw.pokerdice.repository.transaction.MemTransactionManager
import pt.isel.daw.pokerdice.repository.transaction.Transaction
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@Configuration
@ComponentScan("pt.isel")
open class TestConfig {
    @Bean
    open fun passwordEncoder() = BCryptPasswordEncoder()

    @Bean
    open fun tokenEncoder() = Sha256TokenEncoder()

    @Bean
    open fun clock(): Clock = Clock.System

    @Bean
    open fun transaction(): Transaction = MemTransaction()

    @Bean
    open fun trxManager() = MemTransactionManager(transaction())

    @Bean
    open fun usersDomainConfig(): UsersDomainConfig =
        UsersDomainConfig(
            tokenSizeInBytes = 256 / 8,
            tokenTtl = 1.toDuration(DurationUnit.HOURS),
            tokenRollingTtl = 1.toDuration(DurationUnit.HOURS),
            maxTokensPerUser = 3,
        )
}
