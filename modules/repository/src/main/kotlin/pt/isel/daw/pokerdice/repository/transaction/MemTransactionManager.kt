package pt.isel.daw.pokerdice.repository.transaction

class MemTransactionManager: TransactionManager {
    override fun <R> run(block: (Transaction) -> R): R =
        block(MemTransaction())

}