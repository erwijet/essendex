package dev.holewinski.essendex

import dev.holewinski.essendex.db.ManagedTable
import dev.holewinski.essendex.db.SCHEMA
import io.ktor.server.application.Application
import io.ktor.server.application.log
import org.flywaydb.core.Flyway
import org.flywaydb.database.postgresql.PostgreSQLConfigurationExtension
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.transactions.transaction
import org.koin.ktor.ext.getKoin
import java.io.File

fun Application.configureMigrations() {
    val koin = getKoin()
    koin.get<Database>()
    val db = koin.get<DbSettings>()

    val result =
        Flyway
            .configure()
            .also { it.pluginRegister.getPlugin(PostgreSQLConfigurationExtension::class.java).isTransactionalLock = false }
            .dataSource(db.url, db.username, db.password)
            .defaultSchema(SCHEMA)
            .locations("classpath:migrations")
            .validateMigrationNaming(true)
            .cleanDisabled(true)
            .load()
            .migrate()

    if (!result.success) {
        throw Exception("Failed to migrate database: ${result.migrationsExecuted} migrations executed")
    }

    val migrationStmts =
        transaction {
            MigrationUtils.statementsRequiredForDatabaseMigration(
                *ManagedTable.getAll().toTypedArray().also {
                    log.info("Found ${it.size} managed tables.")
                },
            )
        }

    if (migrationStmts.isNotEmpty()) {
        log.error("Database Migration needed!")
        File("./src/main/resources/migration.sql")
            .apply { createNewFile() }
            .apply { writeText(migrationStmts.joinToString(";\n\n", postfix = ";\n")) }
        throw Exception("Database Migration needed!")
    }
}
