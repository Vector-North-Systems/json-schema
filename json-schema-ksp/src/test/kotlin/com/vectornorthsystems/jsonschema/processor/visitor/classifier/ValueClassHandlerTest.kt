package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.Modifier
import com.vectornorthsystems.jsonschema.processor.doubles.ksClassDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksProperty
import com.vectornorthsystems.jsonschema.processor.doubles.ksType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertFailsWith

class ValueClassHandlerTest {

    @Test
    fun `a value class is described by the type it wraps`() {
        // Given a value class that wraps a string:
        val underlying = ksType("kotlin.String")
        val declaration = ksClassDeclaration(
            modifiers = setOf(Modifier.VALUE),
            properties = listOf(ksProperty(type = underlying))
        )

        // When processing...
        val result = ValueClassHandler.process(ksType(declaration))

        // We expect the wrapped type.
        result shouldBe TypeShape.Value(underlying)
    }

    @Test
    fun `properties without a backing field are skipped`() {
        // Given a value class with a computed property before its backing one:
        val underlying = ksType("kotlin.String")
        val declaration = ksClassDeclaration(
            modifiers = setOf(Modifier.VALUE),
            properties = listOf(
                ksProperty(name = "length", type = ksType("kotlin.Int"), hasBackingField = false),
                ksProperty(name = "value", type = underlying),
            )
        )

        // When processing...
        val result = ValueClassHandler.process(ksType(declaration))

        // We expect the type of the backing property.
        result shouldBe TypeShape.Value(underlying)
    }

    @Test
    fun `the underlying type is resolved as a member of the non-null type`() {
        // Given a nullable value class, whose non-null type is distinct:
        val property = ksProperty(type = ksType("kotlin.String"))
        val declaration = ksClassDeclaration(modifiers = setOf(Modifier.VALUE), properties = listOf(property))
        val notNull = ksType(declaration)
        val nullable = ksType(declaration, nullable = true)
        every { nullable.makeNotNullable() } returns notNull

        // When processing...
        ValueClassHandler.process(nullable)

        // We expect the property to be resolved against the non-null type,
        // so the value's nullability doesn't leak into the underlying type.
        verify { property.asMemberOf(notNull) }
    }

    @Test
    fun `a value class without a backing field is unsupported`() {
        // Given a value class whose only property has no backing field:
        val property = ksProperty(type = ksType("kotlin.String"), hasBackingField = false)
        val type = ksType(ksClassDeclaration(modifiers = setOf(Modifier.VALUE), properties = listOf(property)))

        // When processing...
        val result = ValueClassHandler.process(type)

        // We expect it to be unsupported, since there's no underlying value.
        result shouldBe TypeShape.Unsupported("cannot find the underlying value of $type")
    }

    @Test
    fun `a value class without properties is unsupported`() {
        // Given a value class without properties:
        val type = ksType(ksClassDeclaration(modifiers = setOf(Modifier.VALUE)))

        // When processing...
        val result = ValueClassHandler.process(type)

        // We expect it to be unsupported, since there's no underlying value.
        result shouldBe TypeShape.Unsupported("cannot find the underlying value of $type")
    }

    @Test
    fun `a type that is not declared by a class throws`() {
        // Given a type whose declaration isn't a class:
        val type = ksType(ksDeclaration("com.example.Thing"))

        // When processing, we expect an exception, since the chain should never route it here.
        assertFailsWith<ClassCastException> {
            ValueClassHandler.process(type)
        }
    }
}
