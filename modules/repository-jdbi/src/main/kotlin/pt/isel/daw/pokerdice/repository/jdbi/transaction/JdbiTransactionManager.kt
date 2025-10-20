package pt.isel.daw.pokerdice.repository.jdbi.transaction

import org.jdbi.v3.core.Jdbi
import org.springframework.stereotype.Component
import pt.isel.daw.pokerdice.repository.transaction.Transaction
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager

@Component
class JdbiTransactionManager(
    private val jdbi: Jdbi,
) : TransactionManager {
    override fun <R> run(block: (Transaction) -> R): R =
        jdbi.inTransaction<R, Exception> { handle ->
            val transaction = JdbiTransaction(handle,jdbi)
            block(transaction)
        }
}
