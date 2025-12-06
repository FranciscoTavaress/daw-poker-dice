package pt.isel.daw.pokerdice.domain

import kotlinx.datetime.Instant

sealed interface Event {
    data class Message(val id: Long, val msg: String) : Event

    data class KeepAlive(val timestamp: Instant) : Event
}
