package pt.isel.daw.pokerdice.domain.games

import pt.isel.daw.pokerdice.domain.users.User

class Round(
    val position: Position,
    val player: User,
)
