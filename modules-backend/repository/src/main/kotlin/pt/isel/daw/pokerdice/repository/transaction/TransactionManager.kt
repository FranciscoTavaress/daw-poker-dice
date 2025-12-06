package pt.isel.daw.pokerdice.repository.transaction

interface TransactionManager {
    fun <R> run(block: Transaction.() -> R): R
}
