package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksAnnotation
import com.vectornorthsystems.jsonschema.processor.doubles.ksClassDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksFunction
import com.vectornorthsystems.jsonschema.processor.doubles.ksProperty
import com.vectornorthsystems.jsonschema.processor.doubles.ksEnumEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val PACKAGE = "com.fasterxml.jackson.annotation"

private fun jsonProperty(vararg arguments: Pair<String, Any?>) = ksAnnotation("$PACKAGE.JsonProperty", mapOf(*arguments))

private fun jsonValue(vararg arguments: Pair<String, Any?>) = ksAnnotation("$PACKAGE.JsonValue", mapOf(*arguments))

private fun jsonIgnore(vararg arguments: Pair<String, Any?>) = ksAnnotation("$PACKAGE.JsonIgnore", mapOf(*arguments))

class JacksonLibraryTest {

    private val library = JacksonLibrary

    @Test
    fun `a property without annotations keeps its name and is neither ignored nor required`() {
        // Given a property without annotations:
        val property = bodyProperty()

        // When asking the library...
        // We expect no opinion:
        assertNull(library.serialName(property))
        assertFalse(library.isIgnored(property))
        assertFalse(library.isRequired(property))
    }

    @Test
    fun `JsonProperty renames the property, on the property or its constructor parameter`() {
        // Given a property with a name, and another whose constructor parameter has it, where Kotlin puts it:
        listOf(
            bodyProperty(jsonProperty("value" to "user_id")),
            constructorProperty(jsonProperty("value" to "user_id")),
        ).forEach { property ->
            // When asking for its name...
            // We expect the given name:
            assertEquals("user_id", library.serialName(property))
        }
    }

    @Test
    fun `JsonProperty with the default name keeps the property's name`() {
        // Given a property with Jackson's default name, as when only required is set:
        val property = bodyProperty(jsonProperty("value" to "", "required" to true))

        // When asking for its name...
        // We expect no rename:
        assertNull(library.serialName(property))
    }

    @Test
    fun `JsonProperty with required makes the property required`() {
        // Given a property marked as required, on the property or its constructor parameter:
        listOf(
            bodyProperty(jsonProperty("required" to true)),
            constructorProperty(jsonProperty("required" to true)),
        ).forEach { property ->
            // When asking whether it's required...
            // We expect it to be:
            assertTrue(library.isRequired(property))
        }

        // And not when required is off:
        assertFalse(library.isRequired(bodyProperty(jsonProperty("value" to "user_id", "required" to false))))
    }

    @Test
    fun `JsonIgnore ignores the property, unless its value is false`() {
        // Given properties with @JsonIgnore, without a value and with true, on the property or its parameter:
        listOf(
            bodyProperty(jsonIgnore()),
            bodyProperty(jsonIgnore("value" to true)),
            constructorProperty(jsonIgnore()),
        ).forEach { property ->
            // When asking whether it's ignored...
            // We expect it to be:
            assertTrue(library.isIgnored(property))
        }

        // And @JsonIgnore(false), which cancels an ignore, not to be:
        assertFalse(library.isIgnored(bodyProperty(jsonIgnore("value" to false))))
    }

    @Test
    fun `JsonProperty renames an enum entry`() {
        // Given an enum entry with a serial name:
        val entry = ksEnumEntry("ACTIVE", annotations = listOf(jsonProperty("value" to "active")))

        // When asking for its name...
        // We expect the serial name:
        assertEquals("active", library.serialName(entry))
    }

    /**
     * The `Status` enum, with an `ACTIVE` entry and [members].
     */
    private fun status(vararg members: KSDeclaration): KSClassDeclaration = ksClassDeclaration(
        kind = ClassKind.ENUM_CLASS,
        simpleName = "Status",
        declarations = listOf(ksEnumEntry("ACTIVE")) + members,
    )

    @Test
    fun `an enum without JsonValue is written by entry name`() {
        // Given an enum with a plain property and function:
        val enum = status(ksProperty("code", getterAnnotations = emptyList()), ksFunction("describe"))

        // When asking whether its values are custom...
        // We expect not:
        assertNull(library.customEnumValues(enum))
    }

    @Test
    fun `an enum with a JsonValue member can't be described`() {
        // Given enums whose `code` is marked on the property, its getter, its constructor parameter, or a function:
        listOf(
            status(ksProperty("code", annotations = listOf(jsonValue()))),
            status(ksProperty("code", getterAnnotations = listOf(jsonValue()))),
            status(ksFunction("code", annotations = listOf(jsonValue()))),
            status(constructorProperty(jsonValue())),
        ).forEach { enum ->
            // When asking whether its values are custom...
            val reason = library.customEnumValues(enum)

            // We expect the reason, naming the member and the fix:
            val member = enum.declarations.filterNot { it is KSClassDeclaration }.single().simpleName.asString()
            assertEquals(
                "Jackson writes Status as its @JsonValue $member, whose values can't be known at compile time. " +
                        "Name each entry with @JsonProperty instead",
                reason
            )
        }
    }

    @Test
    fun `JsonValue turned off is ignored`() {
        // Given an enum whose member has @JsonValue(false):
        val enum = status(ksProperty("code", annotations = listOf(jsonValue("value" to false))))

        // When asking whether its values are custom...
        // We expect not:
        assertNull(library.customEnumValues(enum))
    }
}
