package dev.holewinski.essendex.db

import dev.holewinski.essendex.EssendexUser
import org.jetbrains.exposed.sql.insertIgnore
import java.util.UUID

suspend fun EssendexUser.resolveId(): UUID =
    query {
        UserTable.insertIgnore {
            it[externalId] = subject
            it[email] = this@resolveId.email
        }

        UserTable
            .select(UserTable.id)
            .where { UserTable.externalId eq subject }
            .single()[UserTable.id]
            .value
    }
