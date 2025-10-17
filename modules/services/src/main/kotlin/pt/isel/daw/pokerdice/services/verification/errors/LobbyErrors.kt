package pt.isel.daw.pokerdice.services.verification.errors


sealed class LobbyError {

    sealed class Creation : LobbyError() {
        data object LobbyAlreadyExists : Creation()
        data object LobbyNameAlreadyExists : Creation()
        data object InvalidLobbyAttributes : Creation()
        data object InvalidLobbyDescription : Creation()
        data object UserAlreadyInLobby : Creation()
        data object InvalidExpectedPlayers : Creation()
        data object InvalidRounds : Creation()
        data object InvalidAnte : Creation()
        data object InvalidInitialBalance : Creation()
        data object InitialBalanceLessThanAnte : Creation()
    }

    sealed class Join : LobbyError() {
        data object UserAlreadyInLobby : Join()
        data object LobbyIsFull : Join()
        data object LobbyNotFound : Join()
        data object LobbyIsNotWaiting : Join()
    }

    sealed class Leave : LobbyError() {
        data object LobbyNotFound : Leave()
        data object UserIsNotInLobby : Leave()
    }
}

