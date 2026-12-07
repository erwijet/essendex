package dev.holewinski.essendex.db

import com.expediagroup.graphql.generator.scalars.ID
import dev.holewinski.essendex.graphql.SleepInterval
import dev.holewinski.essendex.graphql.SleepSampleInput
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.greater
import org.jetbrains.exposed.sql.SqlExpressionBuilder.inList
import org.jetbrains.exposed.sql.SqlExpressionBuilder.less
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.batchUpsert
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.selectAll
import java.time.Instant
import java.util.UUID

fun Transaction.upsertSleepSamples(
    owner: UUID,
    samples: List<Pair<UUID, SleepSampleInput>>,
): Int =
    SleepSampleTable
        .batchUpsert(
            samples,
            SleepSampleTable.ownerId,
            SleepSampleTable.healthKitId,
            onUpdateExclude = listOf(SleepSampleTable.id, SleepSampleTable.ownerId),
            shouldReturnGeneratedValues = false,
        ) { (healthKitId, sample) ->
            this[SleepSampleTable.ownerId] = owner
            this[SleepSampleTable.healthKitId] = healthKitId
            this[SleepSampleTable.stage] = sample.stage
            this[SleepSampleTable.startAt] = sample.startAt.toUtc()
            this[SleepSampleTable.endAt] = sample.endAt.toUtc()
            this[SleepSampleTable.sourceName] = sample.source
        }.size

fun Transaction.deleteSleepSamples(
    owner: UUID,
    healthKitIds: List<UUID>,
): Int =
    SleepSampleTable.deleteWhere {
        (SleepSampleTable.ownerId eq owner) and (SleepSampleTable.healthKitId inList healthKitIds)
    }

fun Transaction.sleepOverlapping(
    owner: UUID,
    from: Instant,
    to: Instant,
): List<SleepInterval> =
    SleepSampleTable
        .selectAll()
        .where {
            (SleepSampleTable.ownerId eq owner) and
                (SleepSampleTable.startAt less to.toUtc()) and
                (SleepSampleTable.endAt greater from.toUtc())
        }.orderBy(SleepSampleTable.startAt to SortOrder.ASC)
        .map(ResultRow::toSleepInterval)

private fun ResultRow.toSleepInterval() =
    SleepInterval(
        id = ID(this[SleepSampleTable.id].value.toString()),
        stage = this[SleepSampleTable.stage],
        startAt = this[SleepSampleTable.startAt].toInstant(),
        endAt = this[SleepSampleTable.endAt].toInstant(),
    )
