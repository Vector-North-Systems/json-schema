package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.vectornorthsystems.jsonschema.processor.doubles.ksClassDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import io.kotest.matchers.shouldBe
import io.mockk.every
import kotlin.test.Test

class LibraryTypeHandlerTest {

    @Test
    fun `a library type is unsupported, naming the type`() {
        // Given a library type such as BigDecimal:
        val type = ksType(ksClassDeclaration(qualifiedName = "java.math.BigDecimal"))

        // When processing...
        val result = LibraryTypeHandler.process(type)

        // We expect it to be unsupported, with its qualified name in the reason.
        result shouldBe TypeShape.Unsupported("library types like java.math.BigDecimal aren't supported yet")
    }

    @Test
    fun `a library type without a qualified name is unsupported, naming the type`() {
        // Given a type whose declaration has no qualified name:
        val type = ksType(ksDeclaration(null)).also { every { it.toString() } returns "Local" }

        // When processing...
        val result = LibraryTypeHandler.process(type)

        // We expect it to be unsupported, falling back to the type itself in the reason.
        result shouldBe TypeShape.Unsupported("library types like Local aren't supported yet")
    }
}
