package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.ClassKind
import com.vectornorthsystems.jsonschema.processor.doubles.ksClassDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksEnumEntry
import com.vectornorthsystems.jsonschema.processor.doubles.ksType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import kotlin.test.assertFailsWith

class EnumHandlerTest {

    @Test
    fun `an enum is described by its entries in declaration order`() {
        // Given an enum with three entries:
        val entries = listOf(ksEnumEntry("RED"), ksEnumEntry("GREEN"), ksEnumEntry("BLUE"))
        val declaration = ksClassDeclaration(kind = ClassKind.ENUM_CLASS, declarations = entries)

        // When processing...
        val result = EnumHandler.process(ksType(declaration))

        // We expect its entries, the same declarations, in declaration order.
        result shouldBe TypeShape.EnumOf(entries)
    }

    @Test
    fun `declarations that are not entries are ignored`() {
        // Given an enum with entries, a nested class and a function:
        val red = ksEnumEntry("RED")
        val green = ksEnumEntry("GREEN")
        val declaration = ksClassDeclaration(
            kind = ClassKind.ENUM_CLASS,
            declarations = listOf(
                red,
                ksClassDeclaration(kind = ClassKind.CLASS, simpleName = "Helper"),
                ksDeclaration("com.example.Color.describe"),
                green,
            )
        )

        // When processing...
        val result = EnumHandler.process(ksType(declaration))

        // We expect only the entries, the same declarations, in order.
        result shouldBe TypeShape.EnumOf(listOf(red, green))
    }

    @Test
    fun `an enum without entries has no values`() {
        // Given an enum without entries:
        val declaration = ksClassDeclaration(kind = ClassKind.ENUM_CLASS)

        // When processing...
        val result = EnumHandler.process(ksType(declaration))

        // We expect no entries.
        result shouldBe TypeShape.EnumOf(emptyList())
    }

    @Test
    fun `a type that is not declared by a class throws`() {
        // Given a type whose declaration isn't a class:
        val type = ksType(ksDeclaration("com.example.Thing"))

        // When processing, we expect an exception, since the chain should never route it here.
        assertFailsWith<ClassCastException> {
            EnumHandler.process(type)
        }
    }
}
