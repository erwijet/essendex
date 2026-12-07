package dev.holewinski.essendex.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import dev.holewinski.essendex.DbSettings
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.DatabaseConfig
import org.jetbrains.exposed.sql.Schema
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

const val SCHEMA = "essendex"

fun hikariDataSource(settings: DbSettings) =
    HikariDataSource(
        HikariConfig().apply {
            driverClassName = "org.postgresql.Driver"
            jdbcUrl = settings.url
            username = settings.username
            password = settings.password
            maximumPoolSize = 10
        },
    )

fun connectDatabase(dataSource: HikariDataSource) =
    Database.connect(
        datasource = dataSource,
        databaseConfig = DatabaseConfig { defaultSchema = Schema(SCHEMA) },
    )

suspend fun <T> query(block: Transaction.() -> T): T = newSuspendedTransaction(Dispatchers.IO) { block() }
