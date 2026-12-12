package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.SchemaFormat
import com.vectornorthsystems.jsonschema.processor.PrimitiveType
import com.vectornorthsystems.jsonschema.processor.doubles.ksProperty
import com.vectornorthsystems.jsonschema.processor.node.ObjectNode
import com.vectornorthsystems.jsonschema.processor.node.PrimitiveNode
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * An enum entry, which KSP gives as a [KSType] whose declaration is named after the entry.
 */
private fun enumEntry(name: String): KSType = mockk { every { declaration.simpleName.asString() } returns name }

private fun formatAnnotation(entry: String) = schemaAnnotation("SchemaFormat", "format" to enumEntry(entry))

class FormatAnnotationsTest {

    private lateinit var logger: KSPLogger
    private lateinit var rule: FormatAnnotations

    @BeforeTest
    fun before() {
        logger = mockk(relaxed = true)
        rule = FormatAnnotations(logger)
    }

    @Test
    fun `format on a non-primitive property is an error`() {
        // Given a property declaration with a format:
        val property = ksProperty(annotations = listOf(formatAnnotation("DATE")))

        // When processing it against an object node...
        rule.apply(property, propertyNode(declaration = ObjectNode("Test")))

        // We expect the error to be logged against the property:
        verify { logger.error("@SchemaFormat only applies to String properties", property) }
    }

    @Test
    fun `format on a non-string primitive is an error and leaves the node untouched`() {
        // Given a property declaration with a format:
        val property = ksProperty(annotations = listOf(formatAnnotation("DATE")))

        // And an integer node:
        val node = PrimitiveNode(PrimitiveType.INTEGER)

        // When processing...
        rule.apply(property, propertyNode(declaration = node))

        // We expect the error to be logged, and no format written:
        verify { logger.error("@SchemaFormat only applies to String properties", property) }
        assertNull(node.format)
    }

    @Test
    fun `format on an enum is an error and leaves the node untouched`() {
        // Given a property declaration with a format:
        val property = ksProperty(annotations = listOf(formatAnnotation("DATE")))

        // And a string node that is an enum:
        val node = PrimitiveNode(PrimitiveType.STRING, enum = listOf("A", "B"))

        // When processing...
        rule.apply(property, propertyNode(declaration = node))

        // We expect the error to be logged, and no format written:
        verify { logger.error("@SchemaFormat only applies to String properties", property) }
        assertNull(node.format)
    }

    @Test
    fun `string properties without format are left untouched`() {
        // Given a property declaration without a format:
        val property = unannotated()

        // And a string node:
        val node = PrimitiveNode(PrimitiveType.STRING)

        // When processing...
        rule.apply(property, propertyNode(declaration = node))

        // We expect no format and no errors:
        assertNull(node.format)
        logger.verifyNoErrors()
    }

    @Test
    fun `format on a string property is written to the node`() {
        SchemaFormat.Format.entries.forEach { format ->
            // Given a property declaration with each supported format:
            val property = ksProperty(annotations = listOf(formatAnnotation(format.name)))

            // And a string node:
            val node = PrimitiveNode(PrimitiveType.STRING)

            // When processing...
            rule.apply(property, propertyNode(declaration = node))

            // We expect the format's JSON schema value to be written to the node:
            assertEquals(format.value, node.format)
        }

        // And no errors:
        logger.verifyNoErrors()
    }
}
