package dev.holewinski.essendex

import io.ktor.server.config.ApplicationConfig

enum class Mode {
    LOCAL,
    PRODUCTION,
    ;

    companion object {
        fun from(config: ApplicationConfig) = valueOf(config.property("mode").getString().uppercase())
    }
}

data class DbSettings(
    val url: String,
    val username: String,
    val password: String,
) {
    companion object {
        fun from(config: ApplicationConfig) =
            config.config("db").run {
                DbSettings(
                    url = property("url").getString(),
                    username = property("username").getString(),
                    password = property("password").getString(),
                )
            }
    }
}

data class BucketSettings(
    val endpoint: String,
    val region: String,
    val name: String,
    val accessKeyId: String,
    val secretAccessKey: String,
) {
    companion object {
        fun from(config: ApplicationConfig) =
            config.config("bucket").run {
                BucketSettings(
                    endpoint = property("endpoint").getString(),
                    region = property("region").getString(),
                    name = property("name").getString(),
                    accessKeyId = property("accessKeyId").getString(),
                    secretAccessKey = property("secretAccessKey").getString(),
                )
            }
    }
}

data class OidcSettings(
    val issuer: String,
    val audience: String,
) {
    companion object {
        fun from(config: ApplicationConfig) =
            config.config("oidc").run {
                OidcSettings(
                    issuer = property("issuer").getString(),
                    audience = property("audience").getString(),
                )
            }
    }
}
