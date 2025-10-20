package pt.isel.daw.pokerdice.http.pipeline

import org.springframework.core.MethodParameter
import org.springframework.stereotype.Component
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.services.game.MatchService

@Component
class MatchArgumentResolver(
    private val matchService: MatchService,
) : HandlerMethodArgumentResolver {
    override fun supportsParameter(parameter: MethodParameter): Boolean {
        return parameter.parameterType == Match::class.java
    }

    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?,
    ): Any? {
//        val request =
//            webRequest.getNativeRequest(HttpServletRequest::class.java)
//                ?: throw IllegalArgumentException("TODO()")
//
//        val pathVariables =
//            request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE)
//                as? Map<String, String> ?: emptyMap()
//
//        val matchIdStr =
//            pathVariables[PATH_VARIABLE_NAME]
//                ?: throw IllegalArgumentException("$PATH_VARIABLE_NAME is missing")
//
//        val matchId = UUID.fromString(matchIdStr)
//
//        return matchService.getMatch(matchId) // TODO()
        TODO()
    }

    companion object {
        const val PATH_VARIABLE_NAME = "matchId"
    }
}
