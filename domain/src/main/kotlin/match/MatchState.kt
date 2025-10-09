package pt.isel.domain.match

sealed class MatchState {
    data object PLAYING : MatchState()
    data object FINISHED : MatchState()
}