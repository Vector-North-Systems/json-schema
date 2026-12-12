package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.vectornorthsystems.jsonschema.processor.doubles.ksProperty
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DescriptiveAnnotationsTest {

    private val rule = DescriptiveAnnotations()

    @Test
    fun `properties without title and description add no such values to the node`() {
        // Given a property declaration without title or description:
        val property = unannotated()

        // And the supplied node:
        val node = propertyNode()

        // When processing...
        rule.apply(property, node)

        // We expect nothing to be written to the node:
        assertNull(node.title)
        assertNull(node.description)
    }

    @Test
    fun `properties with a title and description write them to the node`() {
        // Given a property declaration with a title and a description:
        val property = ksProperty(
            annotations = listOf(
                schemaAnnotation("SchemaTitle", "text" to "A title"),
                schemaAnnotation("SchemaDescription", "text" to "A description"),
            )
        )

        // And the supplied node:
        val node = propertyNode()

        // When processing...
        rule.apply(property, node)

        // We expect both values to be written to the node:
        assertEquals("A title", node.title)
        assertEquals("A description", node.description)
    }

    @Test
    fun `a title without a description only writes the title`() {
        // Given a property declaration with a title only:
        val property = ksProperty(annotations = listOf(schemaAnnotation("SchemaTitle", "text" to "A title")))

        // And the supplied node:
        val node = propertyNode()

        // When processing...
        rule.apply(property, node)

        // We expect the title to be written, and the description to stay empty:
        assertEquals("A title", node.title)
        assertNull(node.description)
    }
}
