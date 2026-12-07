package dev.holewinski.essendex.graphql

import com.expediagroup.graphql.generator.extensions.toGraphQLContext
import com.expediagroup.graphql.generator.scalars.ID
import com.expediagroup.graphql.server.ktor.DefaultKtorGraphQLContextFactory
import dev.holewinski.essendex.EssendexUser
import dev.holewinski.essendex.InvalidId
import dev.holewinski.essendex.Unauthenticated
import dev.holewinski.essendex.db.resolveId
import graphql.GraphQLContext
import graphql.schema.DataFetchingEnvironment
import io.ktor.server.auth.principal
import io.ktor.server.request.ApplicationRequest
import java.util.UUID

data class Viewer(
    val id: UUID,
)

class ViewerContextFactory : DefaultKtorGraphQLContextFactory() {
    override suspend fun generateContext(request: ApplicationRequest): GraphQLContext =
        listOfNotNull(
            request.call.principal<EssendexUser>()?.let { Viewer::class to Viewer(it.resolveId()) },
        ).toMap().toGraphQLContext()
}

val DataFetchingEnvironment.viewer: Viewer
    get() = graphQlContext.get<Viewer>(Viewer::class) ?: throw Unauthenticated()

fun ID.toUUID(): UUID = runCatching { UUID.fromString(value) }.getOrElse { throw InvalidId(value) }
