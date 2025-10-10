package pt.isel.daw.pokerdice.repository

interface TransactionManager {
    fun <R> run(block: (Transaction) -> R): R
}
