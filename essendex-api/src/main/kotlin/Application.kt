package dev.holewinski.essendex

import dev.holewinski.essendex.graphql.configureGraphQL
import io.ktor.server.application.Application

fun main(args: Array<String>) =
    io.ktor.server.netty.EngineMain
        .main(args)

suspend fun Application.module() {
    configureKoin()
    configureMonitoring()
    configureMigrations()
    configureAuthentication()
    configureErrorHandling()
    configureGraphQL()
    configureRouting()
}
