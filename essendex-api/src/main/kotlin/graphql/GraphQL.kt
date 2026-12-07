package dev.holewinski.essendex.graphql

import com.expediagroup.graphql.server.ktor.GraphQL
import com.expediagroup.graphql.server.ktor.graphQLPostRoute
import com.expediagroup.graphql.server.ktor.graphQLSDLRoute
import com.expediagroup.graphql.server.ktor.graphiQLRoute
import dev.holewinski.essendex.EssendexAuthSchemes
import dev.holewinski.essendex.Mode
import dev.holewinski.essendex.storage.PhotoStore
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.authenticateWithOptional
import io.ktor.server.routing.routing
import io.ktor.utils.io.ExperimentalKtorApi
import org.koin.ktor.ext.inject

@OptIn(ExperimentalKtorApi::class)
fun Application.configureGraphQL() {
    val auth by inject<EssendexAuthSchemes>()
    val photos by inject<PhotoStore>()
    val mode by inject<Mode>()

    install(GraphQL) {
        schema {
            packages = listOf("dev.holewinski.essendex.graphql")
            queries = listOf(TimelineQuery())
            mutations = listOf(SleepMutation(), MealMutation(photos))
            hooks = EssendexSchemaHooks()
        }
        server {
            contextFactory = ViewerContextFactory()
        }
    }

    routing {
        authenticateWithOptional(auth.user) {
            graphQLPostRoute()
        }
        graphQLSDLRoute()
        if (mode == Mode.LOCAL) graphiQLRoute()
    }
}
