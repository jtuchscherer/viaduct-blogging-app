package org.tuchscherer.complexity

import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.tuchscherer.config.ViaductSchemas
import viaduct.service.api.ExecutionInput
import viaduct.service.api.ExecutionResult
import viaduct.service.api.SchemaId
import viaduct.service.api.Viaduct
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor

/**
 * Covers each execution entry point of [GuardedViaduct]: rejection must never reach the delegate,
 * and in-budget queries must reach it untouched.
 *
 * The delegate is a strict mock: any call that is not stubbed throws, so a rejected query
 * that reached Viaduct would fail these tests without an explicit `verify`.
 */
class GuardedViaductTest {

    private val delegate = mockk<Viaduct>()

    private val withinLimits = ExecutionInput.create("{ posts { id } }")

    // Scores above QueryComplexityGuard.MAX_COMPLEXITY (see QueryComplexityIntegrationTest).
    private val overBudget = ExecutionInput.create("{ postsConnection(first: 50) { edges { node { id author { id } } } } }")

    private fun guarded(maxDepth: Int = QueryComplexityGuard.MAX_DEPTH) =
        GuardedViaduct(delegate, QueryComplexityGuard(QueryFieldComplexityCalculator(), maxDepth = maxDepth))

    @Test
    fun `reactiveExecute rejects an over-budget query with a single standard result`() = runTest {
        val results = guarded().reactiveExecute(overBudget, SchemaId.Base).toList()

        val result = results.single() as ExecutionResult.Standard
        val error = result.errors.single()
        assertTrue(error.message.startsWith("maximum query complexity exceeded"), error.message)
        assertNull(result.getData())
    }

    @Test
    fun `reactiveExecute rejection serializes as a GraphQL error response`() = runTest {
        val result = guarded().reactiveExecute(overBudget, SchemaId.Base).toList().single()

        val spec = result.toSpecification()
        assertEquals(setOf("errors", "data"), spec.keys)
        assertNull(spec["data"])
        @Suppress("UNCHECKED_CAST")
        val errors = spec["errors"] as List<Map<String, Any?>>
        assertTrue((errors.single()["message"] as String).startsWith("maximum query complexity exceeded"))
    }

    @Test
    fun `reactiveExecute rejects when the depth limit is exceeded`() = runTest {
        val tooDeep = ExecutionInput.create("{ posts { author { posts { author { id } } } } }")

        val result = guarded(maxDepth = 2).reactiveExecute(tooDeep, SchemaId.Base).toList().single() as ExecutionResult.Standard

        assertTrue(result.errors.single().message.startsWith("maximum query depth exceeded"), result.errors.toString())
    }

    @Test
    fun `reactiveExecute passes an in-budget query through to the delegate unchanged`() = runTest {
        val expected = mockk<ExecutionResult.Standard>()
        val delegated: Flow<ExecutionResult> = flowOf(expected)
        every { delegate.reactiveExecute(withinLimits, SchemaId.Base) } returns delegated

        val flow = guarded().reactiveExecute(withinLimits, SchemaId.Base)

        assertSame(delegated, flow)
        assertSame(expected, flow.toList().single())
    }

    @Test
    fun `reactiveExecute forwards the requested schema to the delegate`() = runTest {
        val admin = ViaductSchemas.schemaIdFor(ViaductSchemas.ADMIN)
        val expected = mockk<ExecutionResult.Standard>()
        every { delegate.reactiveExecute(withinLimits, admin) } returns flowOf(expected)

        assertSame(expected, guarded().reactiveExecute(withinLimits, admin).toList().single())
    }

    @Test
    fun `execute rejects an over-budget query without calling the delegate`() = runTest {
        val result = guarded().execute(overBudget, SchemaId.Base)

        assertTrue(result.errors.single().message.startsWith("maximum query complexity exceeded"), result.errors.toString())
        assertNull(result.getData())
        assertEquals(setOf("errors", "data"), result.toSpecification().keys)
    }

    @Test
    fun `execute rejects when the depth limit is exceeded`() = runTest {
        val tooDeep = ExecutionInput.create("{ posts { author { posts { author { id } } } } }")

        val result = guarded(maxDepth = 2).execute(tooDeep, SchemaId.Base)

        assertTrue(result.errors.single().message.startsWith("maximum query depth exceeded"), result.errors.toString())
    }

    @Test
    fun `execute returns the delegate result for an in-budget query`() = runTest {
        val expected = mockk<ExecutionResult.Standard>()
        coEvery { delegate.execute(withinLimits, SchemaId.Base) } returns expected

        assertSame(expected, guarded().execute(withinLimits, SchemaId.Base))
    }

    @Test
    fun `execute forwards the requested schema to the delegate`() = runTest {
        val admin = ViaductSchemas.schemaIdFor(ViaductSchemas.ADMIN)
        val expected = mockk<ExecutionResult.Standard>()
        coEvery { delegate.execute(withinLimits, admin) } returns expected

        assertSame(expected, guarded().execute(withinLimits, admin))
    }

    @Test
    fun `executeAsync rejects an over-budget query with an already completed future`() {
        val future = guarded().executeAsync(overBudget, SchemaId.Base, directExecutor)

        assertTrue(future.isDone)
        val result = future.get()
        assertTrue(result.errors.single().message.startsWith("maximum query complexity exceeded"), result.errors.toString())
        assertNull(result.getData())
    }

    @Test
    fun `executeAsync rejects when the depth limit is exceeded`() {
        val tooDeep = ExecutionInput.create("{ posts { author { posts { author { id } } } } }")

        val result = guarded(maxDepth = 2).executeAsync(tooDeep, SchemaId.Base, directExecutor).get()

        assertTrue(result.errors.single().message.startsWith("maximum query depth exceeded"), result.errors.toString())
    }

    @Test
    fun `executeAsync returns the delegate future for an in-budget query`() {
        val delegated = CompletableFuture.completedFuture(mockk<ExecutionResult.Standard>())
        every { delegate.executeAsync(withinLimits, SchemaId.Base, directExecutor) } returns delegated

        assertSame(delegated, guarded().executeAsync(withinLimits, SchemaId.Base, directExecutor))
    }

    @Test
    fun `executeAsync forwards the schema and executor to the delegate`() {
        val admin = ViaductSchemas.schemaIdFor(ViaductSchemas.ADMIN)
        val delegated = CompletableFuture.completedFuture(mockk<ExecutionResult.Standard>())
        every { delegate.executeAsync(withinLimits, admin, directExecutor) } returns delegated

        assertSame(delegated, guarded().executeAsync(withinLimits, admin, directExecutor))
    }

    private val directExecutor = Executor { it.run() }
}
