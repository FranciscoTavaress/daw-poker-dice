package pt.isel.http

import java.net.URI

object Uris {
    const val PREFIX = "/api"
    private const val HOME = PREFIX

    fun home(): URI = URI(HOME)

    object Users {
        const val CREATE = "$PREFIX/users"
        const val TOKEN = "$PREFIX/users/token"
        const val HOME = "$PREFIX/me"
        const val LOGOUT = "$PREFIX/logout"
        // const val GET_BY_ID = "$PREFIX/users/{id}"

        // fun byId(id: Int): URI = UriTemplate(GET_BY_ID).expand(id)

        fun home(): URI = URI(HOME)

        fun login(): URI = URI(TOKEN)

        fun register(): URI = URI(CREATE)
    }

    object Lobby {
        const val CREATE = "$PREFIX/lobbies"
        const val JOIN = "$PREFIX/lobbies/join/{lobbyId}"
        const val EXIT = "$PREFIX/lobbies/EXIT/{lobbyId}"
        const val DELETE = "$PREFIX/lobbies/"
        const val GET_ALL = "$PREFIX/lobbies"

    }

}