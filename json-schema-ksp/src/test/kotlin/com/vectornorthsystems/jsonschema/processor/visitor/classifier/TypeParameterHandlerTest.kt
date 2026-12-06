package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.vectornorthsystems.jsonschema.processor.doubles.ksDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksType
import com.vectornorthsystems.jsonschema.processor.doubles.ksTypeParameter
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import kotlin.test.assertFailsWith

class TypeParameterHandlerTest {

    @Test
    fun `a type parameter is unsupported, naming the parameter`() {
        // Given a type that is declared by the type parameter T:
        val type = ksType(ksTypeParameter("T"))

        // When processing...
        val result = TypeParameterHandler.process(type)

        // We expect it to be unsupported, since there's no type argument to describe.
        result shouldBe TypeShape.Unsupported(
            "The type parameter T has no type argument to describe; use a concrete type."
        )
    }

    @Test
    fun `a type that is not declared by a type parameter throws`() {
        // Given a type whose declaration isn't a type parameter:
        val type = ksType(ksDeclaration("com.example.Thing"))

        // When processing, we expect an exception, since the chain should never route it here.
        assertFailsWith<ClassCastException> {
            TypeParameterHandler.process(type)
        }
    }
}
