package dev.holewinski.essendex

import dev.holewinski.essendex.db.connectDatabase
import dev.holewinski.essendex.db.hikariDataSource
import dev.holewinski.essendex.storage.PhotoStore
import dev.holewinski.essendex.storage.S3PhotoStore
import dev.holewinski.essendex.storage.s3Client
import io.ktor.server.application.Application
import io.ktor.server.application.install
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun Application.configureKoin() {
    val config = environment.config

    install(Koin) {
        slf4jLogger()

        modules(
            module {
                single { Mode.from(config) }
                single { DbSettings.from(config) }
                single { BucketSettings.from(config) }
                single { OidcSettings.from(config) }
                single { hikariDataSource(get()) }
                single { connectDatabase(get()) }
                single { s3Client(get()) }
                single<PhotoStore> { S3PhotoStore(get(), get<BucketSettings>().name) }
            },
        )
    }
}
