package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.vectornorthsystems.jsonschema.processor.doubles.ksClassDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.kotest.matchers.types.shouldBeTypeOf
import kotlin.test.Test
import kotlin.test.assertFailsWith

class ObjectHandlerTest {

    @Test
    fun `a class is described by its declaration`() {
        // Given a type declared by a class:
        val declaration = ksClassDeclaration(simpleName = "Fruit")

        // When processing...
        val result = ObjectHandler.process(ksType(declaration))

        // We expect an object holding that very declaration.
        result shouldBe TypeShape.Object(declaration)
        result.shouldBeTypeOf<TypeShape.Object>().declaration shouldBeSameInstanceAs declaration
    }

    @Test
    fun `a type that is not declared by a class throws`() {
        // Given a type whose declaration isn't a class:
        val type = ksType(ksDeclaration("com.example.Thing"))

        // When processing, we expect an exception, since the chain should never route it here.
        assertFailsWith<ClassCastException> {
            ObjectHandler.process(type)
        }
    }
}
