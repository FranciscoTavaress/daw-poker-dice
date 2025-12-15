package pt.isel.daw.pokerdice.http

import org.springframework.web.util.UriTemplate
import java.net.URI
import java.util.UUID

object Uris {
    const val PREFIX = "/chelas-poker-dice"
    const val HOME = PREFIX

    fun home(): URI = URI(HOME)

    object Users {
        const val BASE = "/users"
        const val GET_BY_ID = "user/{id}"
        const val HOME = "$PREFIX/me"

        const val CREATE_ADMIN = "$PREFIX/admin"
        const val CREATE_USER = "$PREFIX/users"
        const val ALL = "$PREFIX/all/users"
        const val TOKEN = "$PREFIX/users/login"
        const val LOGIN = "$PREFIX/login"
        const val   LOGOUT = "$PREFIX/logout"
        const val INVITATION = "$PREFIX/users/invitation"


        fun byId(id: Int): URI = UriTemplate(GET_BY_ID).expand(id)

        fun byUuid(id: UUID): URI = UriTemplate(GET_BY_ID).expand(id)

        fun home(): URI = URI(HOME)

        fun login(): URI = URI(TOKEN)

        fun register(): URI = URI(CREATE_USER)
    }

    object Lobby {
        const val CREATE = "$PREFIX/lobbies"
        const val JOIN = "$PREFIX/lobbies/join/{lobbyId}"
        const val LEAVE = "$PREFIX/lobbies/leave/{lobbyId}"
        const val LIST = "$PREFIX/lobbies"
        const val LOBBY_INFO = "$PREFIX/lobbies/info/{lobbyId}"
        const val GET_BY_ID = "$PREFIX/lobbies/{lobbyId}"
        const val DELETE = "$PREFIX/lobbies/{lobbyId}"
        const val START = "$PREFIX/lobbies/start/{lobbyId}"
        const val LIST_PLAYERS = "$PREFIX/lobbies/{lobbyId}/players"

        fun byId(lobbyId: Int): URI = UriTemplate(GET_BY_ID).expand(lobbyId)

        fun join(lobbyId: Int): URI = UriTemplate(JOIN).expand(lobbyId)

        fun leave(lobbyId: Int): URI = UriTemplate(LEAVE).expand(lobbyId)

        fun delete(lobbyId: Int): URI = UriTemplate(DELETE).expand(lobbyId)

        fun start(lobbyId: Int): URI = UriTemplate(START).expand(lobbyId)
    }

    object Match {
        const val CREATE = "$PREFIX/match/lobby/{lobbyId}"
        const val PLAY = "$PREFIX/match/play/{matchId}"
        const val PLAY_AGAIN = "$PREFIX/match/play/again/{matchId}"
        const val HOLD_DICES = "$PREFIX/match/hold/{matchId}"
        const val HAND = "$PREFIX/match/hand/{matchId}"
        const val ROUND_INFO = "$PREFIX/match/info/{matchId}"
        const val COMPLETE_ROUND = "$PREFIX/match/round/complete/{matchId}"
        const val BEGIN_ROUND = "$PREFIX/match/round/begin/{matchId}"
    }

    object Status {
        const val HOSTNAME = "$PREFIX/status/hostname"
        const val IP = "$PREFIX/status/ip"
    }

    object Chat {
        const val LISTEN = "$PREFIX/chat/listen"
        const val SEND = "$PREFIX/chat/send"
    }
}
