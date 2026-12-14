package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals

class SerializationLibrariesTest {

    @Test
    fun `the serialization libraries include each library once`() {
        // Given the expected libraries:
        val expected = listOf(KotlinxSerializationLibrary, MoshiLibrary, GsonLibrary, JacksonLibrary)

        // When building the serialization libraries...
        val libraries = serializationLibraries(mockk(relaxed = true)).libraries

        // We expect each one exactly once, in any order, since they're combined the same way whatever the order:
        assertEquals(expected.map { it.displayName }.sorted(), libraries.map { it.displayName }.sorted())
    }
}
