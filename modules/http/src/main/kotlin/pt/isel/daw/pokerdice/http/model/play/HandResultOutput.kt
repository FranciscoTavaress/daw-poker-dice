package pt.isel.daw.pokerdice.http.model.play

data class HandResultOutput(
    val hand: List<String>,
    val handRank: String,
)
