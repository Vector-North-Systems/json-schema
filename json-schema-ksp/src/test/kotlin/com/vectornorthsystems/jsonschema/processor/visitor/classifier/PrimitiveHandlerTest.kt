package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.vectornorthsystems.jsonschema.processor.PrimitiveType
import com.vectornorthsystems.jsonschema.processor.doubles.ksDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import com.vectornorthsystems.jsonschema.processor.visitor.knownBooleanTypes
import com.vectornorthsystems.jsonschema.processor.visitor.knownIntegerTypes
import com.vectornorthsystems.jsonschema.processor.visitor.knownNumberTypes
import com.vectornorthsystems.jsonschema.processor.visitor.knownPrimitiveArrayTypes
import com.vectornorthsystems.jsonschema.processor.visitor.knownStringTypes
import com.vectornorthsystems.jsonschema.processor.visitor.knownUnsignedTypes
import io.kotest.matchers.shouldBe
import io.kotest.assertions.withClue
import kotlin.test.Test
import kotlin.test.assertFailsWith

class PrimitiveHandlerTest {

    private val allKnownTypes = knownIntegerTypes + knownUnsignedTypes + knownNumberTypes +
            knownBooleanTypes + knownStringTypes + knownPrimitiveArrayTypes.keys

    // region canHandle

    @Test
    fun `can handle every known primitive type`() {
        allKnownTypes.forEach { name ->
            // Given each known primitive type:
            // We expect it can be handled.
            withClue(name) { PrimitiveHandler.canHandle(ksType(name)) shouldBe true }
        }
    }

    @Test
    fun `can't handle a type that isn't primitive`() {
        // Given a type that isn't primitive:
        val type = ksType("com.example.Fruit")

        // We expect it can't be handled.
        PrimitiveHandler.canHandle(type) shouldBe false
    }

    @Test
    fun `can't handle a type without a qualified name`() {
        // Given a type whose declaration has no qualified name:
        val type = ksType(ksDeclaration(null))

        // We expect it can't be handled.
        PrimitiveHandler.canHandle(type) shouldBe false
    }

    // endregion

    // region process

    @Test
    fun `integer types are integer primitives`() {
        knownIntegerTypes.forEach { name ->
            // Given each integer type, when processing...
            val result = PrimitiveHandler.process(ksType(name))

            // We expect an integer without a minimum.
            withClue(name) { result shouldBe TypeShape.Primitive(PrimitiveType.INTEGER) }
        }
    }

    @Test
    fun `unsigned types are integer primitives that start at zero`() {
        knownUnsignedTypes.forEach { name ->
            // Given each unsigned type, when processing...
            val result = PrimitiveHandler.process(ksType(name))

            // We expect an integer with a minimum of 0.
            withClue(name) { result shouldBe TypeShape.Primitive(PrimitiveType.INTEGER, minimum = 0.0) }
        }
    }

    @Test
    fun `floating point types are number primitives`() {
        knownNumberTypes.forEach { name ->
            // Given each floating point type, when processing...
            val result = PrimitiveHandler.process(ksType(name))

            // We expect a number.
            withClue(name) { result shouldBe TypeShape.Primitive(PrimitiveType.NUMBER) }
        }
    }

    @Test
    fun `boolean types are boolean primitives`() {
        knownBooleanTypes.forEach { name ->
            // Given each boolean type, when processing...
            val result = PrimitiveHandler.process(ksType(name))

            // We expect a boolean.
            withClue(name) { result shouldBe TypeShape.Primitive(PrimitiveType.BOOLEAN) }
        }
    }

    @Test
    fun `string types are string primitives`() {
        knownStringTypes.forEach { name ->
            // Given each string type, when processing...
            val result = PrimitiveHandler.process(ksType(name))

            // We expect a string.
            withClue(name) { result shouldBe TypeShape.Primitive(PrimitiveType.STRING) }
        }
    }

    @Test
    fun `primitive arrays are primitive collections`() {
        knownPrimitiveArrayTypes.keys.forEach { name ->
            // Given each primitive array type, when processing...
            val result = PrimitiveHandler.process(ksType(name))

            // We expect a primitive collection of that array type.
            withClue(name) { result shouldBe TypeShape.PrimitiveCollection(name) }
        }
    }

    @Test
    fun `nullability doesn't change the primitive`() {
        // Given a nullable Int, when processing...
        val result = PrimitiveHandler.process(ksType("kotlin.Int", nullable = true))

        // We expect the same shape as the non-null type.
        result shouldBe TypeShape.Primitive(PrimitiveType.INTEGER)
    }

    @Test
    fun `processing a type that isn't primitive throws`() {
        // Given a type that isn't primitive:
        val type = ksType("com.example.Fruit")

        // When processing, we expect an exception, since canHandle should have been checked first.
        assertFailsWith<NoSuchElementException> {
            PrimitiveHandler.process(type)
        }
    }

    // endregion
}
