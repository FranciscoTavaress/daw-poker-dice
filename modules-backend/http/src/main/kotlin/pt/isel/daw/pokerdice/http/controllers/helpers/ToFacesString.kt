package pt.isel.daw.pokerdice.http.controllers.helpers


fun String.toFacesString() : String =
    mapOf(
        "ACE" to "A", "NINE" to "N","TEN" to "T",
        "JACK" to "J", "QUEEN" to "Q", "KING" to "K"
    )
        .entries
        .fold(this) { str, (k, v) ->
            str.replace(k, v)
        }
        .replace(Regex("[\\[\\]\\s,]"), "")