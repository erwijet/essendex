package dev.holewinski.essendex.graphql

import com.expediagroup.graphql.generator.scalars.ID
import com.expediagroup.graphql.server.operations.Mutation
import dev.holewinski.essendex.NotFound
import dev.holewinski.essendex.db.MealChanges
import dev.holewinski.essendex.db.NewMeal
import dev.holewinski.essendex.db.deleteMeal
import dev.holewinski.essendex.db.deletePhoto
import dev.holewinski.essendex.db.findMeal
import dev.holewinski.essendex.db.findPhoto
import dev.holewinski.essendex.db.insertMeal
import dev.holewinski.essendex.db.query
import dev.holewinski.essendex.db.updateMeal
import dev.holewinski.essendex.storage.PhotoStore
import graphql.schema.DataFetchingEnvironment

private const val MAX_TITLE_LENGTH = 255

private fun String.validTitle() =
    trim().also {
        require(it.isNotEmpty()) { "Title may not be blank" }
        require(it.length <= MAX_TITLE_LENGTH) { "Title may not exceed $MAX_TITLE_LENGTH characters" }
    }

class MealMutation(
    private val photos: PhotoStore,
) : Mutation {
    suspend fun logMeal(
        input: MealInput,
        dfe: DataFetchingEnvironment,
    ): Meal {
        val owner = dfe.viewer.id
        val meal = NewMeal(title = input.title.validTitle(), eatenAt = input.eatenAt, photoId = input.photoId.toUUID())

        return query {
            findPhoto(owner, meal.photoId) ?: throw NotFound("Photo")
            findMeal(owner, insertMeal(owner, meal))!!
        }
    }

    suspend fun updateMeal(
        id: ID,
        input: MealUpdateInput,
        dfe: DataFetchingEnvironment,
    ): Meal {
        val owner = dfe.viewer.id
        val changes = MealChanges(title = input.title?.validTitle(), eatenAt = input.eatenAt)

        return query {
            updateMeal(owner, id.toUUID(), changes)
            findMeal(owner, id.toUUID()) ?: throw NotFound("Meal")
        }
    }

    suspend fun deleteMeal(
        id: ID,
        dfe: DataFetchingEnvironment,
    ): ID {
        val owner = dfe.viewer.id

        val photo =
            query {
                val meal = findMeal(owner, id.toUUID()) ?: throw NotFound("Meal")
                deleteMeal(owner, id.toUUID())
                findPhoto(owner, meal.photoId.toUUID())?.also { deletePhoto(owner, it.id) }
            }

        photo?.let { photos.delete(it.objectKey) }
        return id
    }
}
