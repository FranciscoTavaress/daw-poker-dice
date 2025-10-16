package pt.isel.daw.pokerdice.repository.game

import java.util.UUID

interface RoundsRepository {

    fun isRoundInProgress(matchId: UUID, currentRoundIdx: Int) : Boolean

    fun getIdByMatchAndIndex(matchId: UUID, currentRoundIdx: Int) : Int
}