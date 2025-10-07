// Suppressing all rules for the entire file
@file:Suppress("ktlint")

package pt.isel.repo

/**
 * Yuml class diagram
// Define interfaces
[TransactionManager|block: (Transaction) \-\> R]
[<<TransactionManager>>;TransactionManagerJdbi|block: (Transaction) \-\> R]
[<<Transaction>>;TransactionJdbi|handle: Handle]
[<<RepositoryParticipants>>;RepositoryParticipantsJdbi|handle: Handle]
[<<RepositoryEvents>>;RepositoryEventsJdbi|handle: Handle]
[<<RepositoryTimeSlot>>;RepositoryTimeSlotJdbi|handle: Handle]

// Relations
[TransactionManager]uses-.->[Transaction]
[pt.isel.repo.jdbi.TransactionManagerJdbi]new-.->[pt.isel.repo.jdbi.TransactionJdbi]

[Transaction]->[RepositoryParticipants]
[Transaction]->[RepositoryEvents]
[Transaction]->[RepositoryTimeSlot]

[pt.isel.repo.jdbi.TransactionJdbi]->[RepositoryParticipantsJdbi]
[pt.isel.repo.jdbi.TransactionJdbi]->[RepositoryEventsJdbi]
[pt.isel.repo.jdbi.TransactionJdbi]->[RepositoryTimeSlotJdbi]
 */
interface TransactionManager {
    /**
     * This method creates an instance of Transaction, potentially
     * initializing a JDBC Connection,a JDBI Handle, or another resource,
     * which is then passed as an argument to the Transaction constructor.
     */
    fun <R> run(block: Transaction.() -> R): R
}
