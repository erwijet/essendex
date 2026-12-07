package dev.holewinski.essendex.graphql

import com.expediagroup.graphql.generator.hooks.SchemaGeneratorHooks
import com.expediagroup.graphql.plugin.schema.hooks.SchemaGeneratorHooksProvider
import graphql.GraphQLContext
import graphql.execution.CoercedVariables
import graphql.language.StringValue
import graphql.language.Value
import graphql.schema.Coercing
import graphql.schema.CoercingParseLiteralException
import graphql.schema.CoercingParseValueException
import graphql.schema.CoercingSerializeException
import graphql.schema.GraphQLScalarType
import graphql.schema.GraphQLType
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.Locale
import kotlin.reflect.KType

private object InstantCoercing : Coercing<Instant, String> {
    override fun serialize(
        dataFetcherResult: Any,
        graphQLContext: GraphQLContext,
        locale: Locale,
    ): String = (dataFetcherResult as? Instant)?.toString() ?: throw CoercingSerializeException("Expected an Instant")

    override fun parseValue(
        input: Any,
        graphQLContext: GraphQLContext,
        locale: Locale,
    ): Instant = (input as? String)?.toInstantOrNull() ?: throw CoercingParseValueException("Expected an ISO-8601 instant")

    override fun parseLiteral(
        input: Value<*>,
        variables: CoercedVariables,
        graphQLContext: GraphQLContext,
        locale: Locale,
    ): Instant = (input as? StringValue)?.value?.toInstantOrNull() ?: throw CoercingParseLiteralException("Expected an ISO-8601 instant")
}

private fun String.toInstantOrNull(): Instant? =
    try {
        Instant.parse(this)
    } catch (_: DateTimeParseException) {
        null
    }

val DateTimeScalar: GraphQLScalarType =
    GraphQLScalarType
        .newScalar()
        .name("DateTime")
        .description("An ISO-8601 instant, e.g. 2026-12-06T13:45:00Z")
        .coercing(InstantCoercing)
        .build()

class EssendexSchemaHooks : SchemaGeneratorHooks {
    override fun willGenerateGraphQLType(type: KType): GraphQLType? =
        when (type.classifier) {
            Instant::class -> DateTimeScalar
            else -> null
        }
}

class EssendexSchemaHooksProvider : SchemaGeneratorHooksProvider {
    override fun hooks(): SchemaGeneratorHooks = EssendexSchemaHooks()
}
