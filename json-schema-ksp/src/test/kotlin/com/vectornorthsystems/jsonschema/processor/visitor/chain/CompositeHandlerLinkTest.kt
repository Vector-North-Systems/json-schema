package com.vectornorthsystems.jsonschema.processor.visitor.chain

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.BeforeTest
import kotlin.test.Test

internal class CompositeHandlerLinkTest {

    private lateinit var producer: () -> LinkableHandler<Int, String>

    private lateinit var composite: CompositeHandlerLink<Int, String>

    @BeforeTest
    fun setUp() {
        producer = mockk()
        composite = CompositeHandlerLink(producer)
    }

    private fun linkableHandler(): LinkableHandler<Int, String> = mockk(relaxed = true)

    @Test
    fun `a new composite has no links`() {
        // Considering a freshly created composite:
        // We expect it to hold no links.
        composite.links.shouldBeEmpty()
    }

    @Test
    fun `the producer is not invoked until handle is called`() {
        // Considering a freshly created composite:
        // We expect no link to have been produced yet.
        verify(exactly = 0) { producer.invoke() }
    }

    @Test
    fun `handle adds the produced link`() {
        // Given a producer that supplies a link:
        val link = linkableHandler()
        every { producer.invoke() } returns link

        // When calling handle...
        composite.handle { }

        // We expect the produced link to be the only one in the composite.
        composite.links.size shouldBe 1
        composite.links.single() shouldBeSameInstanceAs link
    }

    @Test
    fun `handle requests a new link from the producer on every call`() {
        // Given a producer that supplies a different link each time:
        val first = linkableHandler()
        val second = linkableHandler()
        val third = linkableHandler()
        every { producer.invoke() } returnsMany listOf(first, second, third)

        // When calling handle three times...
        composite.handle { }
        composite.handle { }
        composite.handle { }

        // We expect a link to be produced for each call.
        verify(exactly = 3) { producer.invoke() }

        // And the links to be kept in the order they were added.
        composite.links shouldContainExactly listOf(first, second, third)
    }

    @Test
    fun `handle applies the consumer to the produced link`() {
        // Given a producer that supplies a link, a predicate and a handler supplier:
        val link = linkableHandler()
        every { producer.invoke() } returns link
        val predicate: Int.() -> Boolean = { this > 0 }
        val supplier: () -> Handler<Int, String> = { mockk() }

        // When calling handle with a consumer that sets both clauses...
        var receiver: LinkableHandler<Int, String>? = null
        composite.handle {
            receiver = this
            whenever(predicate)
            by(supplier)
        }

        // We expect the consumer to receive the produced link.
        receiver shouldBeSameInstanceAs link

        // And both clauses to be set on it.
        verify(exactly = 1) { link.whenever(predicate) }
        verify(exactly = 1) { link.by(supplier) }
    }

    @Test
    fun `the consumer runs before the link is added`() {
        // Given a producer that supplies a link:
        val link = linkableHandler()
        every { producer.invoke() } returns link

        // When calling handle with a consumer that records the number of links...
        var linksSeenByConsumer = -1
        composite.handle {
            linksSeenByConsumer = composite.links.size
        }

        // We expect the link not to have been added while the consumer ran.
        linksSeenByConsumer shouldBe 0

        // But to be there once handle returns.
        composite.links.size shouldBe 1
    }

    @Test
    fun `works with real handler links`() {
        // Given a handler:
        val handler = mockk<Handler<Int, String>>()

        // Considering a composite that produces real handler links:
        val realComposite = CompositeHandlerLink<Int, String> { HandlerLink() }

        // When calling handle with both clauses...
        realComposite.handle {
            whenever { this % 2 == 0 }
            by { handler }
        }

        // We expect a single link holding the predicate...
        val link = realComposite.links.single()
        link.predicate(2) shouldBe true
        link.predicate(3) shouldBe false

        // And the handler supplier.
        link.handlerSupplier() shouldBeSameInstanceAs handler
    }
}
