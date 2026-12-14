package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.vectornorthsystems.jsonschema.processor.doubles.ksAnnotation
import com.vectornorthsystems.jsonschema.processor.doubles.ksEnumEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val PACKAGE = "kotlinx.serialization"

class KotlinxSerializationLibraryTest {

    private val library = KotlinxSerializationLibrary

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
    fun `SerialName renames the property`() {
        // Given a property with a serial name:
        val property = bodyProperty(ksAnnotation("$PACKAGE.SerialName", mapOf("value" to "user_id")))

        // When asking for its name...
        // We expect the serial name:
        assertEquals("user_id", library.serialName(property))
    }

    @Test
    fun `Transient ignores the property`() {
        // Given a transient property:
        val property = bodyProperty(ksAnnotation("$PACKAGE.Transient"))

        // When asking whether it's ignored...
        // We expect it to be:
        assertTrue(library.isIgnored(property))
    }

    @Test
    fun `the JVM Transient is not kotlinx's`() {
        // Given a property marked with the JVM's @Transient, which kotlinx.serialization doesn't read:
        val property = bodyProperty(ksAnnotation("kotlin.jvm.Transient"))

        // When asking whether it's ignored...
        // We expect it not to be:
        assertFalse(library.isIgnored(property))
    }

    @Test
    fun `Required makes the property required`() {
        // Given a property marked as required:
        val property = bodyProperty(ksAnnotation("$PACKAGE.Required"))

        // When asking whether it's required...
        // We expect it to be:
        assertTrue(library.isRequired(property))
    }

    @Test
    fun `SerialName renames an enum entry`() {
        // Given an enum entry with a serial name:
        val entry = ksEnumEntry("ACTIVE", annotations = listOf(ksAnnotation("$PACKAGE.SerialName", mapOf("value" to "active"))))

        // When asking for its name...
        // We expect the serial name:
        assertEquals("active", library.serialName(entry))
    }
}
