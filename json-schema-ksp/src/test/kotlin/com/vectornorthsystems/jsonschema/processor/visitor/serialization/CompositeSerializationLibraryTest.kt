package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.ClassKind
import com.vectornorthsystems.jsonschema.processor.doubles.ksClassDeclaration
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CompositeSerializationLibraryTest {

    private lateinit var logger: KSPLogger

    @BeforeTest
    fun before() {
        logger = mockk(relaxed = true)
    }

    private fun composite(vararg libraries: SerializationLibrary) = CompositeSerializationLibrary(logger, *libraries)

    private fun verifyNoErrors() = verify(exactly = 0) { logger.error(any(), any()) }

    @Test
    fun `no library renaming the property keeps its name`() {
        // Given libraries that don't rename:
        val library = composite(FakeLibrary("A"), FakeLibrary("B"))

        // When asking for the name...
        // We expect no rename, and no errors:
        assertNull(library.serialName(bodyProperty()))
        verifyNoErrors()
    }

    @Test
    fun `one library renaming the property gives its name`() {
        // Given a library that renames among others that don't:
        val library = composite(FakeLibrary("A"), FakeLibrary("B", name = "user_id"))

        // When asking for the name...
        // We expect its name, and no errors:
        assertEquals("user_id", library.serialName(bodyProperty()))
        verifyNoErrors()
    }

    @Test
    fun `libraries agreeing on the name give it`() {
        // Given libraries that rename to the same name:
        val library = composite(FakeLibrary("A", name = "user_id"), FakeLibrary("B", name = "user_id"))

        // When asking for the name...
        // We expect it, and no errors:
        assertEquals("user_id", library.serialName(bodyProperty()))
        verifyNoErrors()
    }

    @Test
    fun `libraries disagreeing on the name is an error`() {
        // Given libraries that rename to different names, and one that doesn't:
        val library = composite(FakeLibrary("A", name = "user_id"), FakeLibrary("B"), FakeLibrary("C", name = "id"))
        val property = bodyProperty()

        // When asking for the name...
        val name = library.serialName(property)

        // We expect no rename, and the error to name each library's opinion:
        assertNull(name)
        verify {
            logger.error(
                "Serialization libraries disagree on the name of this property: A names it 'user_id', C names it 'id'",
                property
            )
        }
    }

    @Test
    fun `any library ignoring the property ignores it`() {
        // When asking libraries where none, and where one, ignores the property...
        // We expect it to be ignored only in the second case:
        assertFalse(composite(FakeLibrary("A"), FakeLibrary("B")).isIgnored(bodyProperty()))
        assertTrue(composite(FakeLibrary("A"), FakeLibrary("B", ignored = true)).isIgnored(bodyProperty()))
    }

    @Test
    fun `any library requiring the property requires it`() {
        // When asking libraries where none, and where one, requires the property...
        // We expect it to be required only in the second case:
        assertFalse(composite(FakeLibrary("A"), FakeLibrary("B")).isRequired(bodyProperty()))
        assertTrue(composite(FakeLibrary("A", required = true), FakeLibrary("B")).isRequired(bodyProperty()))
    }

    @Test
    fun `the display name lists the libraries`() {
        // Given two libraries:
        val library = composite(FakeLibrary("A"), FakeLibrary("B"))

        // When asking for the display name...
        // We expect both:
        assertEquals("A, B", library.displayName)
    }

    @Test
    fun `custom enum values come from the first library that has them`() {
        // Given an enum:
        val enum = ksClassDeclaration(kind = ClassKind.ENUM_CLASS, simpleName = "Status")

        // When asking libraries where none, and where two, write the enum by custom values...
        // We expect none in the first case, and the first library's reason in the second:
        assertNull(composite(FakeLibrary("A"), FakeLibrary("B")).customEnumValues(enum))
        assertEquals(
            "B's reason",
            composite(FakeLibrary("A"), FakeLibrary("B", enumValues = "B's reason"), FakeLibrary("C", enumValues = "C's"))
                .customEnumValues(enum)
        )
    }
}
