package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.vectornorthsystems.jsonschema.processor.doubles.ksAnnotation
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertSame

private const val NAME = "com.example.Name"

class SerializationLibraryTest {

    @Test
    fun `an annotation on the property is found`() {
        // Given a property with the annotation:
        val annotation = ksAnnotation(NAME)
        val property = bodyProperty(annotation)

        // When looking for it...
        // We expect to find it:
        assertSame(annotation, property.serialAnnotation(NAME))
    }

    @Test
    fun `an annotation on the constructor parameter is found`() {
        // Given a property whose constructor parameter has the annotation:
        val annotation = ksAnnotation(NAME)
        val property = constructorProperty(annotation)

        // When looking for it...
        // We expect to find it on the parameter:
        assertSame(annotation, property.serialAnnotation(NAME))
    }

    @Test
    fun `an annotation with the same simple name in another package isn't found`() {
        // Given properties with an annotation named the same, in another package:
        val onProperty = bodyProperty(ksAnnotation("com.other.Name"))
        val onParameter = constructorProperty(ksAnnotation("com.other.Name"))

        // When looking for the annotation...
        // We expect neither to have it:
        assertNull(onProperty.serialAnnotation(NAME))
        assertNull(onParameter.serialAnnotation(NAME))
    }
}
