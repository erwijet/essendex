package dev.holewinski.essendex.db

import dev.holewinski.essendex.graphql.SleepStage
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestampWithTimeZone
import java.time.OffsetDateTime
import java.time.ZoneOffset

fun Table.createdAt() = timestampWithTimeZone("created_at").clientDefault { OffsetDateTime.now(ZoneOffset.UTC) }

open class OwnedTable(
    name: String,
) : UUIDTable(name) {
    val ownerId = reference("owner_id", UserTable, onDelete = ReferenceOption.CASCADE)
}

@ManagedTable
object UserTable : UUIDTable("$SCHEMA.users") {
    val externalId = varchar("external_id", 255).uniqueIndex()
    val email = varchar("email", 255).nullable()
    val createdAt = createdAt()
}

@ManagedTable
object SleepSampleTable : OwnedTable("$SCHEMA.sleep_samples") {
    val healthKitId = uuid("healthkit_id")
    val stage = enumerationByName("stage", 16, SleepStage::class)
    val startAt = timestampWithTimeZone("start_at")
    val endAt = timestampWithTimeZone("end_at")
    val sourceName = varchar("source", 255).nullable()

    init {
        uniqueIndex(ownerId, healthKitId)
        index(false, ownerId, startAt)
    }
}

@ManagedTable
object PhotoTable : OwnedTable("$SCHEMA.photos") {
    val objectKey = varchar("object_key", 255).uniqueIndex()
    val contentType = varchar("content_type", 64)
    val byteSize = long("byte_size")
    val createdAt = createdAt()
}

@ManagedTable
object MealTable : OwnedTable("$SCHEMA.meals") {
    val title = varchar("title", 255)
    val eatenAt = timestampWithTimeZone("eaten_at")
    val photoId = reference("photo_id", PhotoTable, onDelete = ReferenceOption.RESTRICT)
    val createdAt = createdAt()

    init {
        index(false, ownerId, eatenAt)
    }
}
