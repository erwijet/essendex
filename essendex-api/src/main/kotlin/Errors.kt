package dev.holewinski.essendex

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

class NotFound(
    val resource: String,
) : RuntimeException("$resource not found")

class InvalidId(
    val identifier: String,
) : RuntimeException("$identifier is not a valid id")

class Unauthenticated : RuntimeException("Not signed in")

fun Application.configureErrorHandling() {
    install(StatusPages) {
        exception<NotFound> { call, cause -> call.respond(HttpStatusCode.NotFound, cause.message!!) }
        exception<InvalidId> { call, cause -> call.respond(HttpStatusCode.NotFound, cause.message!!) }
        exception<Unauthenticated> { call, cause -> call.respond(HttpStatusCode.Unauthorized, cause.message!!) }
        exception<BadRequestException> { call, cause -> call.respond(HttpStatusCode.BadRequest, cause.message ?: "Bad request") }
    }
}
