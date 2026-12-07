package dev.holewinski.essendex

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.mapPrincipal
import io.ktor.server.auth.oidc.*
import io.ktor.utils.io.ExperimentalKtorApi
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module
import org.koin.ktor.ext.inject
import kotlin.time.Duration.Companion.seconds

data class EssendexUser(
    val subject: String,
    val email: String?,
)

@OptIn(ExperimentalKtorApi::class)
class EssendexAuthSchemes(
    dex: OidcProvider,
) {
    val user =
        dex.jwtBearer.mapPrincipal { token ->
            val info = token.userInfo ?: return@mapPrincipal null
            EssendexUser(info.subject, info.email)
        }
}

@OptIn(ExperimentalKtorApi::class)
suspend fun Application.configureAuthentication() {
    val settings by inject<OidcSettings>()

    val oidc =
        install(Oidc) {
            initialDiscoveryAttempts = 5
            initialDiscoveryRetryDelay = 3.seconds
        }

    val dex =
        oidc.identityProvider("dex") {
            issuer = settings.issuer
            bearer { audience = setOf(settings.audience) }
        }

    loadKoinModules(module { single { EssendexAuthSchemes(dex) } })
}
