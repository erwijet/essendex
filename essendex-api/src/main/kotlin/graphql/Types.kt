package dev.holewinski.essendex.graphql

import com.expediagroup.graphql.generator.annotations.GraphQLDescription
import com.expediagroup.graphql.generator.scalars.ID
import java.time.Instant

enum class SleepStage {
    IN_BED,
    ASLEEP,
    AWAKE,
    CORE,
    DEEP,
    REM,
}

data class SleepInterval(
    val id: ID,
    val stage: SleepStage,
    val startAt: Instant,
    val endAt: Instant,
)

data class Meal(
    val id: ID,
    val title: String,
    val eatenAt: Instant,
    val photoId: ID,
) {
    @GraphQLDescription("Path of the photo on this API; requires the same bearer token")
    val photoPath: String get() = "/photos/${photoId.value}"
}

data class Timeline(
    val sleep: List<SleepInterval>,
    val meals: List<Meal>,
)

data class SleepSampleInput(
    @GraphQLDescription("The HealthKit sample UUID")
    val healthKitId: ID,
    val stage: SleepStage,
    val startAt: Instant,
    val endAt: Instant,
    val source: String?,
)

data class SleepSyncInput(
    val samples: List<SleepSampleInput>,
    val deletedHealthKitIds: List<ID>,
)

data class SleepSyncResult(
    val upserted: Int,
    val deleted: Int,
)

data class MealInput(
    val title: String,
    val eatenAt: Instant,
    val photoId: ID,
)

data class MealUpdateInput(
    val title: String?,
    val eatenAt: Instant?,
)
