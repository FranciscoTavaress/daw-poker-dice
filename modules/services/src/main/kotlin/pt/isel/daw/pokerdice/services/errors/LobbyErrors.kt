package pt.isel.daw.pokerdice.services.errors



sealed class LobbyCreationError {
    data object LobbyAlreadyExists : LobbyCreationError()
    data object LobbyNameAlreadyExists : LobbyCreationError()
    data object InvalidLobbyAttributes : LobbyCreationError()
    data object InvalidLobbyDescription : LobbyCreationError()
    data object UserAlreadyInLobby : LobbyCreationError()
    data object InvalidExpectedPlayers : LobbyCreationError()
    data object InvalidRounds : LobbyCreationError()
    data object InvalidAnte : LobbyCreationError()
    data object InvalidInitialBalance : LobbyCreationError()
    data object InitialBalanceLessThanAnte : LobbyCreationError()
}


sealed class LobbyJoinError {
    data object UserAlreadyInLobby : LobbyJoinError()
    data object LobbyIsFull : LobbyJoinError()
    data object LobbyNotFound : LobbyJoinError()
    data object LobbyIsNotWaiting : LobbyJoinError()
}


sealed class LobbyLeaveError {
    data object LobbyNotFound : LobbyLeaveError()
    data object UserIsNotInLobby : LobbyLeaveError()
}

