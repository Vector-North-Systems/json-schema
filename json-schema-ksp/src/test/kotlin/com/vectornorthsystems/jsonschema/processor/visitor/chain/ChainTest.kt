package com.vectornorthsystems.jsonschema.processor.visitor.chain

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.mockk.*
import io.mockk.impl.annotations.MockK
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith

internal class ChainTest {

    data class TestEvent(
        var name: String
    )

    data class TestOutput(
        var result: String
    )


    @MockK
    private lateinit var handlingContext: HandlingContext<TestEvent, TestOutput>

    @MockK
    private lateinit var handlingContextCreator: () -> HandlingContext<TestEvent, TestOutput>


    private fun getEvent(name: String = "Test Event"): TestEvent {
        return TestEvent(name)
    }

    interface TestHandler : Handler<TestEvent, TestOutput> {
        fun shouldHandle(): Boolean
    }

    private fun getTestHandler(result: TestOutput = mockk(), shouldHandle: Boolean = true): TestHandler {
        return mockk<TestHandler>().also {
            every { it.process(any()) } returns result
            every { it.shouldHandle() } returns shouldHandle
        }
    }

    @BeforeTest
    internal fun setUp() {
        MockKAnnotations.init(this, relaxed = true)

        every { handlingContextCreator.invoke() } returns handlingContext
    }

    @Test
    fun `an empty chain throws`() {
        // Considering an empty chain:
        val emptyChain = Chain.chainOf<TestEvent, TestOutput> { }

        // When calling process, we expect an exception.
        assertFailsWith<IllegalArgumentException> {
            emptyChain.process(getEvent())
        }
    }

    @Test
    fun `an handle clause without whenever throws`() {
        // Considering the following chain (formed by an incomplete handler):
        val chain = Chain.chainOf<TestEvent, TestOutput> {
            handle {
                by { getTestHandler() }
            }
        }

        // When calling process, we expect an exception.
        assertFailsWith<UninitializedPropertyAccessException> {
            chain.process(getEvent())
        }
    }

    @Test
    fun `a handle clause without by throws`() {
        // Considering the following chain (formed by an incomplete handler):
        val chain = Chain.chainOf<TestEvent, TestOutput> {
            handle {
                whenever { name.isNotEmpty() }
            }
        }

        // When calling process, we expect an exception.
        assertFailsWith<UninitializedPropertyAccessException> {
            chain.process(getEvent())
        }
    }

    @Test
    fun `an incomplete chain where no handle captures the data throws`() {
        // Considering the following chain (where no handler can handle the data):
        val chain = Chain.chainOf<TestEvent, TestOutput> {
            handle {
                whenever { false }
            }
        }

        // When calling process, we expect an exception.
        assertFailsWith<IllegalArgumentException> {
            chain.process(mockk("Unhandled event!"))
        }
    }

    @Test
    fun `a handler in the chain should NOT be called when its predicate is false`() {
        // Given a handler/predicate pair with false-returning predicate
        val testHandler = getTestHandler(shouldHandle = false)

        // Considering the following chain:
        val chain = Chain.chainOf {
            handle {
                by { testHandler }
                whenever { testHandler.shouldHandle() }
            }

            handle {
                // A fall-down, catch all handler
                by { getTestHandler() }
                whenever { true }
            }
        }

        // We expect two links on the chain.
        chain.links.size shouldBe 2

        // When calling process...
        val event = getEvent()
        chain.process(event)

        // We expect the predicate to be tested...
        verify { testHandler.shouldHandle() }

        // Although we expect the handler should not to be called.
        verify(exactly = 0) { testHandler.process(event) }
    }

    @Test
    fun `a handler in the chain should always be called when its predicate is true`() {
        val expectedResult = mockk<TestOutput>()
        // Considering the following chain:
        val testHandler = getTestHandler(result = expectedResult, shouldHandle = true)

        val chain = Chain.chainOf {
            handle {
                by { testHandler }
                whenever { testHandler.shouldHandle() }
            }
        }

        // We expect one link on the chain.
        chain.links.size shouldBe 1

        // When calling process...
        val event = getEvent()
        val result = chain.process(event)

        result shouldBe expectedResult

        // We expect the predicate to be tested.
        verify { testHandler.shouldHandle() }

        // We expect the handler to be called.
        verify { testHandler.process(event) }
    }

    @Test
    fun `handler order matters`() {
        val testHandler1 = getTestHandler(shouldHandle = false)
        val testHandler2 = getTestHandler(shouldHandle = false)
        val testHandler3 = getTestHandler(shouldHandle = false)
        val testHandler4 = getTestHandler(shouldHandle = false)
        val testHandler5 = getTestHandler(shouldHandle = true)

        // Considering the following chain of five handlers:
        val chain = Chain.chainOf {
            handle {
                by { testHandler1 }
                whenever { testHandler1.shouldHandle() }
            }

            handle {
                by { testHandler2 }
                whenever { testHandler2.shouldHandle() }
            }

            handle {
                by { testHandler3 }
                whenever { testHandler3.shouldHandle() }
            }

            handle {
                by { testHandler4 }
                whenever { testHandler4.shouldHandle() }
            }

            handle {
                by { testHandler5 }
                whenever { testHandler5.shouldHandle() }
            }
        }

        // We expect five links on the chain.
        chain.links.size shouldBe 5

        // When calling process...
        val event = getEvent()
        chain.process(event)

        // We expect the predicate to be tested five times, in order.
        verify(ordering = Ordering.ORDERED) {
            testHandler1.shouldHandle()
            testHandler2.shouldHandle()
            testHandler3.shouldHandle()
            testHandler4.shouldHandle()
            testHandler5.shouldHandle()
        }

        // We expect only the last handler (the one with the true predicate) to be called.
        verify(exactly = 0) {
            testHandler1.process(event)
            testHandler2.process(event)
            testHandler3.process(event)
            testHandler4.process(event)
        }
        verify(exactly = 1) {
            testHandler5.process(event)
        }
    }

    @Test
    fun `duplicate whenever clauses should fail`() {
        // Considering the following chain (formed by a duplicated 'whenever' clause):
        // When building the chain, we expect an exception.
        assertFailsWith<IllegalArgumentException> {
            Chain.chainOf {
                handle {
                    by { getTestHandler() }
                    whenever { true }
                    whenever { false }
                }
            }
        }
    }

    @Test
    fun `duplicate by clauses should fail`() {
        // Considering the following chain (formed by a duplicated 'by' clause):
        // When building the chain, we expect an exception.
        assertFailsWith<IllegalArgumentException> {

            Chain.chainOf<TestEvent, TestOutput> {
                handle {
                    by { getTestHandler() }
                    by { getTestHandler() }
                    whenever { true }
                }
            }
        }
    }

    @Test
    fun `the error for unhandled data names the data`() {
        // Considering a chain where no handler can handle the data:
        val chain = Chain.chainOf<TestEvent, TestOutput> {
            handle {
                by { getTestHandler() }
                whenever { false }
            }
        }

        // When calling process, we expect an exception...
        val exception = assertFailsWith<IllegalArgumentException> {
            chain.process(getEvent("Unhandled"))
        }

        // That names the data that could not be handled.
        exception.message shouldContain "Unhandled"
    }

    @Test
    fun `predicates after the first match are not evaluated`() {
        // Given a matching handler followed by another one:
        val matchingHandler = getTestHandler(shouldHandle = true)
        val laterHandler = getTestHandler(shouldHandle = true)

        // Considering the following chain:
        val chain = Chain.chainOf {
            handle {
                by { matchingHandler }
                whenever { matchingHandler.shouldHandle() }
            }

            handle {
                by { laterHandler }
                whenever { laterHandler.shouldHandle() }
            }
        }

        // When calling process...
        val event = getEvent()
        chain.process(event)

        // We expect the first handler to process the data.
        verify(exactly = 1) { matchingHandler.process(event) }

        // And the later link to be neither tested nor called.
        verify(exactly = 0) { laterHandler.shouldHandle() }
        verify(exactly = 0) { laterHandler.process(any()) }
    }

    @Test
    fun `only the supplier of the matching link is invoked`() {
        // Given two handler suppliers:
        val skippedSupplier = mockk<() -> TestHandler>()
        every { skippedSupplier.invoke() } returns getTestHandler()
        val matchingSupplier = mockk<() -> TestHandler>()
        every { matchingSupplier.invoke() } returns getTestHandler()

        // Considering a chain where only the second link matches:
        val chain = Chain.chainOf {
            handle {
                by(skippedSupplier)
                whenever { false }
            }

            handle {
                by(matchingSupplier)
                whenever { true }
            }
        }

        // When calling process...
        chain.process(getEvent())

        // We expect only the matching link to supply its handler.
        verify(exactly = 0) { skippedSupplier.invoke() }
        verify(exactly = 1) { matchingSupplier.invoke() }
    }

    @Test
    fun `the handler supplier is invoked on every process call`() {
        // Given a handler supplier:
        val supplier = mockk<() -> TestHandler>()
        every { supplier.invoke() } returns getTestHandler()

        // Considering the following chain:
        val chain = Chain.chainOf {
            handle {
                by(supplier)
                whenever { true }
            }
        }

        // We expect no handler to be supplied while building the chain.
        verify(exactly = 0) { supplier.invoke() }

        // When calling process three times...
        repeat(3) { chain.process(getEvent()) }

        // We expect a handler to be supplied each time (it is not cached).
        verify(exactly = 3) { supplier.invoke() }
    }

    @Test
    fun `a chain routes each event to its own handler`() {
        // Given two handlers with distinct results:
        val fooResult = TestOutput("foo")
        val barResult = TestOutput("bar")
        val fooHandler = getTestHandler(result = fooResult)
        val barHandler = getTestHandler(result = barResult)

        // Considering a chain that dispatches on the event name:
        val chain = Chain.chainOf {
            handle {
                by { fooHandler }
                whenever { name == "foo" }
            }

            handle {
                by { barHandler }
                whenever { name == "bar" }
            }
        }

        // When processing events in alternating order...
        val results = listOf("bar", "foo", "bar").map { chain.process(getEvent(it)) }

        // We expect each to be handled by its own handler.
        results shouldContainExactly listOf(barResult, fooResult, barResult)
        verify(exactly = 1) { fooHandler.process(getEvent("foo")) }
        verify(exactly = 2) { barHandler.process(getEvent("bar")) }
    }

    @Test
    fun `exceptions thrown by a handler propagate`() {
        // Given a handler that fails:
        val failure = IllegalStateException("Handler failed")
        val failingHandler = mockk<TestHandler>()
        every { failingHandler.process(any()) } throws failure

        // Considering the following chain:
        val chain = Chain.chainOf {
            handle {
                by { failingHandler }
                whenever { true }
            }
        }

        // When calling process, we expect the handler's own exception.
        val thrown = assertFailsWith<IllegalStateException> {
            chain.process(getEvent())
        }
        thrown shouldBeSameInstanceAs failure
    }

    @Test
    fun `chainOf builds the chain from the created context links`() {
        // Given a context holding a single link:
        val link = mockk<LinkableHandler<TestEvent, TestOutput>>()
        every { handlingContext.links } returns mutableListOf(link)

        // When building a chain from that context...
        val chain = Chain.chainOf(handlingContextCreator) { }

        // We expect the chain to be formed by the context links.
        chain.links shouldContainExactly listOf(link)
    }

    @Test
    fun chainOf() {
        // Given a handlers context consumer such as:
        val handlersContextConsumer = mockk<(HandlingContext<*, *>) -> Unit>()
        every { handlersContextConsumer.invoke(any()) } just Runs

        // When building a chain...
        val chain = Chain.chainOf(handlingContextCreator, handlersContextConsumer)

        // We expect the creator is requested a new context.
        verify { handlingContextCreator.invoke() }
        // We expect the consumer to be invoked.
        verify { handlersContextConsumer.invoke(any()) }
        // And a non-null chain produced.
        chain.shouldNotBeNull()
    }
}