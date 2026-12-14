package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.vectornorthsystems.jsonschema.processor.doubles.ksAnnotation
import com.vectornorthsystems.jsonschema.processor.doubles.ksEnumEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

private fun serializedName(vararg arguments: Pair<String, Any?>) =
    ksAnnotation("com.google.gson.annotations.SerializedName", mapOf(*arguments))

class GsonLibraryTest {

    private val library = GsonLibrary

    @Test
    fun `a property without annotations keeps its name`() {
        // Given a property without annotations:
        val property = bodyProperty()

        // When asking for its name...
        // We expect no rename:
        assertNull(library.serialName(property))
    }

    @Test
    fun `SerializedName renames the property, on the property or its constructor parameter`() {
        // Given a property with a serialized name, and another whose constructor parameter has it:
        listOf(
            bodyProperty(serializedName("value" to "user_id")),
            constructorProperty(serializedName("value" to "user_id")),
        ).forEach { property ->
            // When asking for its name...
            // We expect the serialized name:
            assertEquals("user_id", library.serialName(property))
        }
    }

    @Test
    fun `alternate names are only read, so the main name is used`() {
        // Given a property with alternate names:
        val property = bodyProperty(serializedName("value" to "user_id", "alternate" to listOf("userId", "id")))

        // When asking for its name...
        // We expect the main one:
        assertEquals("user_id", library.serialName(property))
    }

    @Test
    fun `Gson neither ignores nor requires properties`() {
        // Given a property with a serialized name:
        val property = bodyProperty(serializedName("value" to "user_id"))

        // When asking the library...
        // We expect no opinion:
        assertFalse(library.isIgnored(property))
        assertFalse(library.isRequired(property))
    }

    @Test
    fun `SerializedName renames an enum entry`() {
        // Given an enum entry with a serial name:
        val entry = ksEnumEntry("ACTIVE", annotations = listOf(serializedName("value" to "active")))

        // When asking for its name...
        // We expect the serial name:
        assertEquals("active", library.serialName(entry))
    }
}
