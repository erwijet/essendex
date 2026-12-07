package dev.holewinski.essendex.graphql

import com.expediagroup.graphql.generator.annotations.GraphQLDescription
import com.expediagroup.graphql.generator.scalars.ID
import com.expediagroup.graphql.server.operations.Query
import dev.holewinski.essendex.db.findMeal
import dev.holewinski.essendex.db.mealsBetween
import dev.holewinski.essendex.db.query
import dev.holewinski.essendex.db.sleepOverlapping
import graphql.schema.DataFetchingEnvironment
import java.time.Duration
import java.time.Instant

private val maxTimelineWindow = Duration.ofDays(62)

class TimelineQuery : Query {
    @GraphQLDescription("Sleep intervals overlapping, and meals eaten within, the half-open window [from, to)")
    suspend fun timeline(
        from: Instant,
        to: Instant,
        dfe: DataFetchingEnvironment,
    ): Timeline {
        require(from < to) { "'from' must be before 'to'" }
        require(Duration.between(from, to) <= maxTimelineWindow) { "Window may not exceed $maxTimelineWindow" }

        val owner = dfe.viewer.id
        return query { Timeline(sleep = sleepOverlapping(owner, from, to), meals = mealsBetween(owner, from, to)) }
    }

    suspend fun meal(
        id: ID,
        dfe: DataFetchingEnvironment,
    ): Meal? = dfe.viewer.id.let { owner -> query { findMeal(owner, id.toUUID()) } }
}
