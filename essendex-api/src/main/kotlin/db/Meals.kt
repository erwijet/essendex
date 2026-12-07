package dev.holewinski.essendex.db

import com.expediagroup.graphql.generator.scalars.ID
import dev.holewinski.essendex.graphql.Meal
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.greaterEq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.less
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import java.time.Instant
import java.util.UUID

data class NewMeal(
    val title: String,
    val eatenAt: Instant,
    val photoId: UUID,
)

data class MealChanges(
    val title: String?,
    val eatenAt: Instant?,
)

fun Transaction.mealsBetween(
    owner: UUID,
    from: Instant,
    to: Instant,
): List<Meal> =
    MealTable
        .selectAll()
        .where {
            (MealTable.ownerId eq owner) and
                (MealTable.eatenAt greaterEq from.toUtc()) and
                (MealTable.eatenAt less to.toUtc())
        }.orderBy(MealTable.eatenAt to SortOrder.ASC)
        .map(ResultRow::toMeal)

fun Transaction.findMeal(
    owner: UUID,
    id: UUID,
): Meal? =
    MealTable
        .selectAll()
        .where { (MealTable.ownerId eq owner) and (MealTable.id eq id) }
        .singleOrNull()
        ?.toMeal()

fun Transaction.insertMeal(
    owner: UUID,
    meal: NewMeal,
): UUID =
    MealTable
        .insertAndGetId {
            it[ownerId] = owner
            it[title] = meal.title
            it[eatenAt] = meal.eatenAt.toUtc()
            it[photoId] = meal.photoId
        }.value

fun Transaction.updateMeal(
    owner: UUID,
    id: UUID,
    changes: MealChanges,
): Int =
    MealTable.update({ (MealTable.ownerId eq owner) and (MealTable.id eq id) }) { row ->
        changes.title?.let { row[title] = it }
        changes.eatenAt?.let { row[eatenAt] = it.toUtc() }
    }

fun Transaction.deleteMeal(
    owner: UUID,
    id: UUID,
): Int = MealTable.deleteWhere { (MealTable.ownerId eq owner) and (MealTable.id eq id) }

private fun ResultRow.toMeal() =
    Meal(
        id = ID(this[MealTable.id].value.toString()),
        title = this[MealTable.title],
        eatenAt = this[MealTable.eatenAt].toInstant(),
        photoId = ID(this[MealTable.photoId].value.toString()),
    )
