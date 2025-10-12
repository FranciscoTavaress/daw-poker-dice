package pt.isel.daw.pokerdice.services

import jakarta.inject.Named
import pt.isel.daw.pokerdice.domain.annotations.SimpleName
import pt.isel.daw.pokerdice.domain.sketch.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.*

sealed class LobbyCreationError {
    data object LobbyAlreadyExists : LobbyCreationError()
    data object LobbyNameAlreadyExists : LobbyCreationError()
    data object InvalidLobbyAttributes : LobbyCreationError()
    data object InvalidLobbyDescription : LobbyCreationError()
    data object UserAlreadyInLobby : LobbyCreationError()
}
typealias LobbyCreationResult = Either<LobbyCreationError, UUID>

sealed class LobbyJoinError {
    data object UserAlreadyInLobby : LobbyJoinError()
    data object LobbyIsFull : LobbyJoinError()
}
typealias LobbyJoinResult = Either<LobbyJoinError, UUID>

sealed class LobbyError {
    data object LobbyNotFound : LobbyError()
}

@Named
class LobbiesService(
    private val transactionManager: TransactionManager,
) {
    fun createLobby(){
        /**
         * 1. O user precisa de estar autenticado.
         * 2. verificar o input do user(regras de dominio)
         * 3. verificar se o user não está em algum Lobbie ativo
         * 4. caso tudo esteje bem cria se um novo lobby e cria-se um novo player.
         * (os players estao associados ao user e ao lobbie)
         *
         * Repos: Lobbies + Players
         * */
    }

    fun joinLobby(){
        /**
         * 1. o user precisa de estar autenticado
         * 2. Verificar se o lobby ainda pode receber um user
         * 3. Se sim, cria um player
         *      3.1 - se quando entra o lobby fica cheio atualizar o lobby
         *      3.2 - cria um novo match
         * 4. Se não, dá erro
         *
         * Repos: Lobbies + Players + Match
         * */
    }

    fun getAvailableLobbies(){
        /**
         * 1. Lista de todos os Lobbies visiveis
         *    , ou seja, aqueles que não tem uma
         *    match a decorrer e que não esteja
         *    fechada.
         *
         * Repos: Lobbies
         * */
    }


}