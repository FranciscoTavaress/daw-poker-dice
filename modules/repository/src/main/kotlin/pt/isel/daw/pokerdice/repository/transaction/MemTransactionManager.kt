package pt.isel.daw.pokerdice.repository.transaction

class MemTransactionManager(val t: Transaction): TransactionManager {
    override fun <R> run(block: (Transaction) -> R): R =
        block(t)
}