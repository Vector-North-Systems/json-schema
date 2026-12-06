package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.vectornorthsystems.jsonschema.processor.doubles.ksType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeTypeOf
import io.mockk.every
import kotlin.test.Test

class CollectionHandlerTest {

    @Test
    fun `an collection of elements of unknown type returns unsupported`() {
        // Given a CollectionHandler... when processing:

        val type = ksType("std.vector").also { every { it.toString() } returns "std.vector" }

        val result = CollectionHandler.process(type)
        // Always returns unsupported type.
        result.shouldBeTypeOf<TypeShape.Unsupported>()

        result.reason shouldBe "cannot resolve the element type of std.vector"
    }

    @Test
    fun `a star projected collection returns unsupported`() {
        // Given a collection whose element is a star projection (no resolvable type):
        val type = ksType("std.vector", null).also { every { it.toString() } returns "std.vector<*>" }

        // When processing...
        val result = CollectionHandler.process(type)

        // We expect it to be unsupported, since the element type can't be resolved.
        result.shouldBeTypeOf<TypeShape.Unsupported>()
        result.reason shouldBe "cannot resolve the element type of std.vector<*>"
    }

    @Test
    fun `an collection of elements of valid type returns collection`() {
        // Given a CollectionHandler... when processing:

        val type = ksType("std.int")
        val collection = ksType(qualifiedName = "std.vector", type)
            .also { every { it.toString() } returns "std.vector" }

        val result = CollectionHandler.process(collection)
        // Returns a collection of the element type.
        result.shouldBeTypeOf<TypeShape.Collection>()
        result.element shouldBe type
    }

    @Test
    fun `only the first type argument is the element type`() {
        // Given a type with more than one type argument:
        val first = ksType("std.int")
        val second = ksType("std.string")
        val type = ksType("std.pair_vector", first, second)

        // When processing...
        val result = CollectionHandler.process(type)

        // We expect the element to be the first argument.
        result shouldBe TypeShape.Collection(first)
    }
}
