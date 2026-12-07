package dev.holewinski.essendex.graphql

import com.expediagroup.graphql.generator.annotations.GraphQLDescription
import com.expediagroup.graphql.server.operations.Mutation
import dev.holewinski.essendex.db.deleteSleepSamples
import dev.holewinski.essendex.db.query
import dev.holewinski.essendex.db.upsertSleepSamples
import graphql.schema.DataFetchingEnvironment

private const val MAX_BATCH = 2_000

class SleepMutation : Mutation {
    @GraphQLDescription("Upserts HealthKit sleep samples by their HealthKit id and removes samples deleted from HealthKit")
    suspend fun syncSleep(
        input: SleepSyncInput,
        dfe: DataFetchingEnvironment,
    ): SleepSyncResult {
        require(input.samples.size + input.deletedHealthKitIds.size <= MAX_BATCH) { "Send at most $MAX_BATCH changes per sync" }
        require(input.samples.all { it.startAt <= it.endAt }) { "Every sample must start before it ends" }

        val owner = dfe.viewer.id
        val samples = input.samples.map { it.healthKitId.toUUID() to it }
        val deletions = input.deletedHealthKitIds.map { it.toUUID() }

        return query {
            SleepSyncResult(
                upserted = upsertSleepSamples(owner, samples),
                deleted = deleteSleepSamples(owner, deletions),
            )
        }
    }
}
