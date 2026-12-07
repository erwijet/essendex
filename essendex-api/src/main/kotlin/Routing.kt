package dev.holewinski.essendex

import dev.holewinski.essendex.routing.photoRouter
import io.ktor.server.application.Application
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.response.respondText
import io.ktor.server.routing.RoutingContext
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun Application.configureRouting() {
    routing {
        get("/readyz") {
            call.respondText("ok")
        }

        photoRouter()
    }
}

fun RoutingContext.param(k: String): String = call.parameters[k] ?: throw BadRequestException("Missing parameter: '$k'")
