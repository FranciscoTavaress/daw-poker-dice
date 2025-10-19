package pt.isel.daw.pokerdice.http.mappers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.Failure
import pt.isel.daw.pokerdice.utils.Success

fun <E, T> handler(
    result: Either<E, T>,
    successStatus: HttpStatus,
    mapFunction: (E) -> Pair<StatusCode, Problem>,
): ResponseEntity<*> =
    when (result) {
        is Success ->
            ResponseEntity
                .status(successStatus)
                .body(result.value)

        is Failure -> {
            val (status, problem) = mapFunction(result.value)
            Problem.response(status, problem)
        }
    }
