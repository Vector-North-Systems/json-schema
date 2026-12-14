package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.vectornorthsystems.jsonschema.processor.doubles.ksAnnotation
import com.vectornorthsystems.jsonschema.processor.doubles.ksEnumEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun json(vararg arguments: Pair<String, Any?>) = ksAnnotation("com.squareup.moshi.Json", mapOf(*arguments))

class MoshiLibraryTest {

    private val library = MoshiLibrary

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
    fun `Json renames the property, on the property or its constructor parameter`() {
        // Given a property with a name, and another whose constructor parameter has it:
        listOf(
            bodyProperty(json("name" to "user_id")),
            constructorProperty(json("name" to "user_id")),
        ).forEach { property ->
            // When asking for its name...
            // We expect the given name:
            assertEquals("user_id", library.serialName(property))
        }
    }

    @Test
    fun `Json with the unset name keeps the property's name`() {
        // Given a property with Moshi's default name, as when only ignore is set:
        val property = bodyProperty(json("name" to "\u0000", "ignore" to false))

        // When asking for its name...
        // We expect no rename:
        assertNull(library.serialName(property))
    }

    @Test
    fun `Json with ignore ignores the property`() {
        // Given a property with ignore set, on the property or its constructor parameter:
        listOf(
            bodyProperty(json("ignore" to true)),
            constructorProperty(json("ignore" to true)),
        ).forEach { property ->
            // When asking whether it's ignored...
            // We expect it to be:
            assertTrue(library.isIgnored(property))
        }
    }

    @Test
    fun `Json without ignore doesn't ignore the property`() {
        // Given properties with a name only, and with ignore explicitly off:
        listOf(
            bodyProperty(json("name" to "user_id")),
            bodyProperty(json("ignore" to false)),
        ).forEach { property ->
            // When asking whether it's ignored...
            // We expect it not to be:
            assertFalse(library.isIgnored(property))
        }
    }

    @Test
    fun `Json renames an enum entry`() {
        // Given an enum entry with a serial name:
        val entry = ksEnumEntry("ACTIVE", annotations = listOf(json("name" to "active")))

        // When asking for its name...
        // We expect the serial name:
        assertEquals("active", library.serialName(entry))
    }
}
