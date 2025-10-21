package pt.isel.daw.pokerdice.http

import org.springframework.web.util.UriTemplate
import java.net.URI
import java.util.UUID

object Uris {
    const val PREFIX = "/api"
    const val HOME = PREFIX

    fun home(): URI = URI(HOME)

    object Users {
        const val CREATE = "$PREFIX/users"
        const val ALL = "$PREFIX/all/users"
        const val TOKEN = "$PREFIX/users/token"
        const val LOGOUT = "$PREFIX/logout"
        const val GET_BY_ID = "$PREFIX/users/{id}"
        const val HOME = "$PREFIX/me"

        fun byId(id: Int): URI = UriTemplate(GET_BY_ID).expand(id)

        fun byUuid(id: UUID): URI = UriTemplate(GET_BY_ID).expand(id)

        fun home(): URI = URI(HOME)

        fun login(): URI = URI(TOKEN)

        fun register(): URI = URI(CREATE)
    }

    object Lobby {
        const val CREATE = "$PREFIX/lobbies"
        const val JOIN = "$PREFIX/lobbies/join/{lobbyId}"
        const val LEAVE = "$PREFIX/lobbies/leave/{lobbyId}"
        const val LIST = "$PREFIX/lobbies"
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
        const val PLAY = "$PREFIX/match/{matchId}/play"
        const val PLAY_AGAIN = "$PREFIX/match/{matchId}/play/again"
        const val HOLD_DICES = "$PREFIX/match/{matchId}/hold"
        const val GET_HAND = "$PREFIX/match/{matchId}/hand"
        const val GET_HANDS = "$PREFIX/match/{matchId}/hands"
        const val COMPLETE_ROUND = "$PREFIX/match/{matchId}/round/complete"
        const val BEGIN_ROUND = "$PREFIX/match/{matchId}/round/begin"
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
