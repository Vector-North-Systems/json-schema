package com.vectornorthsystems.jsonschema.processor.visitor.chain

import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.mockk.mockk
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith

internal class HandlerLinkTest {

    private lateinit var link: HandlerLink<String, Int>

    @BeforeTest
    fun setUp() {
        link = HandlerLink()
    }

    @Test
    fun `predicate is uninitialized until whenever is called`() {
        // Considering a link without a 'whenever' clause:
        // When reading its predicate, we expect an exception.
        assertFailsWith<UninitializedPropertyAccessException> {
            link.predicate
        }
    }

    @Test
    fun `handler supplier is uninitialized until by is called`() {
        // Considering a link without a 'by' clause:
        // When reading its handler supplier, we expect an exception.
        assertFailsWith<UninitializedPropertyAccessException> {
            link.handlerSupplier
        }
    }

    @Test
    fun `whenever stores the predicate`() {
        // Given a predicate:
        val predicate: String.() -> Boolean = { startsWith("a") }

        // When setting it through a 'whenever' clause...
        link.whenever(predicate)

        // We expect the link to hold that very predicate.
        link.predicate shouldBeSameInstanceAs predicate
    }

    @Test
    fun `the stored predicate is evaluated with the data as receiver`() {
        // Considering a link whose predicate reads the data as its receiver:
        link.whenever { length > 3 }

        // When evaluating it, we expect the result to depend on the data passed in.
        link.predicate("abcd") shouldBe true
        link.predicate("abc") shouldBe false
    }

    @Test
    fun `by stores the handler supplier`() {
        // Given a supplier of a handler:
        val handler = mockk<Handler<String, Int>>()
        val supplier: () -> Handler<String, Int> = { handler }

        // When setting it through a 'by' clause...
        link.by(supplier)

        // We expect the link to hold that very supplier, which supplies the handler.
        link.handlerSupplier shouldBeSameInstanceAs supplier
        link.handlerSupplier() shouldBeSameInstanceAs handler
    }

    @Test
    fun `by does not invoke the supplier eagerly`() {
        // Given a supplier that counts its invocations:
        var invocations = 0

        // When setting it through a 'by' clause...
        link.by {
            invocations++
            mockk()
        }

        // We expect it not to have been invoked yet.
        invocations shouldBe 0
    }

    @Test
    fun `by and whenever can be called in any order`() {
        // Given a handler:
        val handler = mockk<Handler<String, Int>>()

        // When setting 'whenever' before 'by'...
        link.whenever { true }
        link.by { handler }

        // We expect both clauses to be in place.
        link.predicate("anything") shouldBe true
        link.handlerSupplier() shouldBeSameInstanceAs handler
    }

    @Test
    fun `a second whenever clause throws`() {
        // Considering a link that already has a 'whenever' clause:
        link.whenever { true }

        // When adding another one, we expect an exception...
        val exception = assertFailsWith<IllegalArgumentException> {
            link.whenever { false }
        }

        // That explains the problem.
        exception.message shouldBe "Can't have more than one 'whenever' clause!"
    }

    @Test
    fun `a second whenever clause does not replace the first predicate`() {
        // Considering a link that already has a 'whenever' clause:
        link.whenever { true }

        // When a second one is rejected...
        assertFailsWith<IllegalArgumentException> {
            link.whenever { false }
        }

        // We expect the first predicate to remain in place.
        link.predicate("anything") shouldBe true
    }

    @Test
    fun `a second by clause throws`() {
        // Considering a link that already has a 'by' clause:
        link.by { mockk() }

        // When adding another one, we expect an exception...
        val exception = assertFailsWith<IllegalArgumentException> {
            link.by { mockk() }
        }

        // That explains the problem.
        exception.message shouldBe "Can't have more than one 'by' clause!"
    }

    @Test
    fun `a second by clause does not replace the first supplier`() {
        // Considering a link that already has a 'by' clause:
        val first = mockk<Handler<String, Int>>()
        link.by { first }

        // When a second one is rejected...
        assertFailsWith<IllegalArgumentException> {
            link.by { mockk() }
        }

        // We expect the first supplier to remain in place.
        link.handlerSupplier() shouldBeSameInstanceAs first
    }
}
