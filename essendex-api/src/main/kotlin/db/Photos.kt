package dev.holewinski.essendex.db

import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import java.util.UUID

data class StoredPhoto(
    val id: UUID,
    val objectKey: String,
    val contentType: String,
)

fun Transaction.insertPhoto(
    owner: UUID,
    objectKey: String,
    contentType: String,
    byteSize: Long,
): UUID =
    PhotoTable
        .insertAndGetId {
            it[ownerId] = owner
            it[PhotoTable.objectKey] = objectKey
            it[PhotoTable.contentType] = contentType
            it[PhotoTable.byteSize] = byteSize
        }.value

fun Transaction.findPhoto(
    owner: UUID,
    id: UUID,
): StoredPhoto? =
    PhotoTable
        .selectAll()
        .where { (PhotoTable.ownerId eq owner) and (PhotoTable.id eq id) }
        .singleOrNull()
        ?.let { StoredPhoto(it[PhotoTable.id].value, it[PhotoTable.objectKey], it[PhotoTable.contentType]) }

fun Transaction.deletePhoto(
    owner: UUID,
    id: UUID,
): Int = PhotoTable.deleteWhere { (PhotoTable.ownerId eq owner) and (PhotoTable.id eq id) }
