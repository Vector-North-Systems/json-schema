package com.vectornorthsystems.jsonschema.processor.visitor.binding

import com.google.devtools.ksp.symbol.ClassKind
import com.vectornorthsystems.jsonschema.processor.doubles.ksAnnotation
import com.vectornorthsystems.jsonschema.processor.doubles.ksClassDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksEnumEntry
import com.vectornorthsystems.jsonschema.processor.doubles.ksProperty
import com.vectornorthsystems.jsonschema.processor.visitor.serialization.FakeLibrary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val PACKAGE = "com.vectornorthsystems.jsonschema"

class SerialBindingImplTest {

    @Test
    fun `a property keeps its name unless a library renames it`() {
        // Given a property:
        val property = ksProperty(name = "userId")

        // When binding it with a library that doesn't rename, and with one that does...
        val kept = SerialBindingImpl(FakeLibrary()).property(property, hasNoDefault = false)
        val renamed = SerialBindingImpl(FakeLibrary(name = "user_id")).property(property, hasNoDefault = false)

        // We expect its own name, then the library's:
        assertEquals("userId", kept.name)
        assertEquals("user_id", renamed.name)
    }

    @Test
    fun `a property is excluded by SchemaExclude or a library`() {
        // Given a plain property, and an excluded one:
        val plain = ksProperty()
        val excluded = ksProperty(annotations = listOf(ksAnnotation("$PACKAGE.SchemaExclude")))

        // When binding them...
        // We expect only the marked one, or any one a library ignores, to be excluded:
        assertFalse(SerialBindingImpl(FakeLibrary()).property(plain, hasNoDefault = true).excluded)
        assertTrue(SerialBindingImpl(FakeLibrary()).property(excluded, hasNoDefault = true).excluded)
        assertTrue(SerialBindingImpl(FakeLibrary(ignored = true)).property(plain, hasNoDefault = true).excluded)
    }

    @Test
    fun `a property is required without a default, by SchemaRequired or by a library`() {
        // Given a plain property, and a marked one:
        val plain = ksProperty()
        val marked = ksProperty(annotations = listOf(ksAnnotation("$PACKAGE.SchemaRequired")))

        // When binding them...
        val binding = SerialBindingImpl(FakeLibrary())

        // We expect a property with a default not to be required, unless marked or required by a library:
        assertFalse(binding.property(plain, hasNoDefault = false).required)
        assertTrue(binding.property(plain, hasNoDefault = true).required)
        assertTrue(binding.property(marked, hasNoDefault = false).required)
        assertTrue(SerialBindingImpl(FakeLibrary(required = true)).property(plain, hasNoDefault = false).required)
    }

    @Test
    fun `an enum entry keeps its name unless a library renames it`() {
        // Given an enum entry:
        val entry = ksEnumEntry("ACTIVE")

        // When naming it with a library that doesn't rename, and with one that does...
        // We expect its own name, then the library's:
        assertEquals("ACTIVE", SerialBindingImpl(FakeLibrary()).enumEntryName(entry))
        assertEquals("active", SerialBindingImpl(FakeLibrary(name = "active")).enumEntryName(entry))
    }

    @Test
    fun `custom enum values come from the library`() {
        // Given an enum:
        val enum = ksClassDeclaration(kind = ClassKind.ENUM_CLASS, simpleName = "Status")

        // When asking with a library that writes entry names, and with one that doesn't...
        // We expect no reason, then the library's:
        assertNull(SerialBindingImpl(FakeLibrary()).customEnumValues(enum))
        assertEquals("a reason", SerialBindingImpl(FakeLibrary(enumValues = "a reason")).customEnumValues(enum))
    }
}
