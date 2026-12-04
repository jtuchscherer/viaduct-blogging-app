package org.tuchscherer.complexity

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import viaduct.service.api.ExecutionInput
import viaduct.service.api.ExecutionResult
import viaduct.service.api.GraphQLError
import viaduct.service.api.SchemaId
import viaduct.service.api.Viaduct
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor

/**
 * Wraps a [Viaduct] instance with a [QueryComplexityGuard] that runs before each execution.
 * Queries exceeding the configured complexity or depth limits are rejected without ever
 * reaching Viaduct's resolvers. Sits entirely on Viaduct's @StableApi surface — the guard
 * is the only place graphql-java appears.
 */
class GuardedViaduct(
    private val delegate: Viaduct,
    private val guard: QueryComplexityGuard,
) : Viaduct {

    override suspend fun execute(executionInput: ExecutionInput, schemaId: SchemaId): ExecutionResult.Standard =
        guard.check(executionInput.operationText, executionInput.variables)
            ?.let(::abortResult)
            ?: delegate.execute(executionInput, schemaId)

    override fun reactiveExecute(executionInput: ExecutionInput, schemaId: SchemaId): Flow<ExecutionResult> =
        guard.check(executionInput.operationText, executionInput.variables)
            ?.let { flowOf(abortResult(it)) }
            ?: delegate.reactiveExecute(executionInput, schemaId)

    override fun executeAsync(
        executionInput: ExecutionInput,
        schemaId: SchemaId,
        executor: Executor,
    ): CompletableFuture<ExecutionResult.Standard> =
        guard.check(executionInput.operationText, executionInput.variables)
            ?.let { CompletableFuture.completedFuture(abortResult(it)) }
            ?: delegate.executeAsync(executionInput, schemaId, executor)

    override fun getAppliedScopes(schemaId: SchemaId): Set<String>? =
        delegate.getAppliedScopes(schemaId)

    private fun abortResult(error: GraphQLError): ExecutionResult.Standard = AbortedResult(error)

    // toSpecification() below emits an explicit `data: null`, so the data entry is present.
    private class AbortedResult(error: GraphQLError) : ExecutionResult.Standard {
        override val errors: List<GraphQLError> = listOf(error)
        override val isDataPresent: Boolean = true
        override val extensions: Map<Any, Any?>? = null
        override fun getData(): Map<String, Any?>? = null
        override fun toSpecification(): Map<String, Any?> = mapOf(
            "errors" to errors.map { e ->
                buildMap<String, Any?> {
                    put("message", e.message)
                    if (e.extensions.isNotEmpty()) put("extensions", e.extensions)
                }
            },
            "data" to null,
        )
    }
}
