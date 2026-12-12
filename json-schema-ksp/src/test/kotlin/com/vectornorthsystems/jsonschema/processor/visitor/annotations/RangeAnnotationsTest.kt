package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.google.devtools.ksp.processing.KSPLogger
import com.vectornorthsystems.jsonschema.processor.PrimitiveType
import com.vectornorthsystems.jsonschema.processor.doubles.ksProperty
import com.vectornorthsystems.jsonschema.processor.node.ObjectNode
import com.vectornorthsystems.jsonschema.processor.node.PrimitiveNode
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RangeAnnotationsTest {

    private lateinit var logger: KSPLogger
    private lateinit var rule: RangeAnnotations

    @BeforeTest
    fun before() {
        logger = mockk(relaxed = true)
        rule = RangeAnnotations(logger)
    }

    @Test
    fun `a non-finite minimum is an error`() {
        listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).forEach { minimum ->
            // Given a property declaration with a minimum that is not a finite number:
            val property = ksProperty(annotations = listOf(schemaAnnotation("SchemaMinimum", "value" to minimum)))

            // When processing it against an integer node...
            rule.apply(property, propertyNode(declaration = PrimitiveNode(PrimitiveType.INTEGER)))

            // We expect the error to be logged:
            verify { logger.error("@SchemaMinimum must be finite, found $minimum", property) }
        }
    }

    @Test
    fun `a non-finite maximum is an error`() {
        listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).forEach { maximum ->
            // Given a property declaration with a maximum that is not a finite number:
            val property = ksProperty(annotations = listOf(schemaAnnotation("SchemaMaximum", "value" to maximum)))

            // When processing it against an integer node...
            rule.apply(property, propertyNode(declaration = PrimitiveNode(PrimitiveType.INTEGER)))

            // We expect the error to be logged:
            verify { logger.error("@SchemaMaximum must be finite, found $maximum", property) }
        }
    }

    @Test
    fun `limits on a non-number property are an error and leave the node untouched`() {
        // Given a property declaration with a minimum and a maximum:
        val property = ksProperty(
            annotations = listOf(
                schemaAnnotation("SchemaMinimum", "value" to 1.0),
                schemaAnnotation("SchemaMaximum", "value" to 5.0),
            )
        )

        // And a string node:
        val node = PrimitiveNode(PrimitiveType.STRING)

        // When processing...
        rule.apply(property, propertyNode(declaration = node))

        // We expect the error to be logged, and no limits written:
        verify { logger.error("@SchemaMinimum and @SchemaMaximum only apply to number properties", property) }
        assertNull(node.minimum)
        assertNull(node.maximum)
    }

    @Test
    fun `limits on a non-primitive property are an error`() {
        // Given a property declaration with a minimum:
        val property = ksProperty(annotations = listOf(schemaAnnotation("SchemaMinimum", "value" to 1.0)))

        // When processing it against an object node...
        rule.apply(property, propertyNode(declaration = ObjectNode("Test")))

        // We expect the error to be logged:
        verify { logger.error("@SchemaMinimum and @SchemaMaximum only apply to number properties", property) }
    }

    @Test
    fun `a minimum greater than the maximum is an error`() {
        // Given a property declaration whose minimum is above its maximum:
        val property = ksProperty(
            annotations = listOf(
                schemaAnnotation("SchemaMinimum", "value" to 10.0),
                schemaAnnotation("SchemaMaximum", "value" to 5.0),
            )
        )

        // When processing it against an integer node...
        rule.apply(property, propertyNode(declaration = PrimitiveNode(PrimitiveType.INTEGER)))

        // We expect the error to be logged:
        verify { logger.error("@SchemaMinimum(10.0) is greater than @SchemaMaximum(5.0)", property) }
    }

    @Test
    fun `integer properties without limits are left untouched`() {
        // Given a property declaration without limits:
        val property = unannotated()

        // And an integer node:
        val node = PrimitiveNode(PrimitiveType.INTEGER)

        // When processing...
        rule.apply(property, propertyNode(declaration = node))

        // We expect no limits and no errors:
        assertNull(node.minimum)
        assertNull(node.maximum)
        logger.verifyNoErrors()
    }

    @Test
    fun `limits on integer and number properties are written to the node`() {
        listOf(PrimitiveType.INTEGER, PrimitiveType.NUMBER).forEach { type ->
            // Given a property declaration with a minimum and a maximum:
            val property = ksProperty(
                annotations = listOf(
                    schemaAnnotation("SchemaMinimum", "value" to 1.0),
                    schemaAnnotation("SchemaMaximum", "value" to 5.0),
                )
            )

            // And a node of each number type:
            val node = PrimitiveNode(type)

            // When processing...
            rule.apply(property, propertyNode(declaration = node))

            // We expect both limits to be written to the node:
            assertEquals(1.0, node.minimum)
            assertEquals(5.0, node.maximum)
        }

        // And no errors:
        logger.verifyNoErrors()
    }

    @Test
    fun `a minimum alone leaves the maximum untouched`() {
        // Given a property declaration with a minimum only:
        val property = ksProperty(annotations = listOf(schemaAnnotation("SchemaMinimum", "value" to 1.0)))

        // And an integer node:
        val node = PrimitiveNode(PrimitiveType.INTEGER)

        // When processing...
        rule.apply(property, propertyNode(declaration = node))

        // We expect only the minimum to be written, and no errors:
        assertEquals(1.0, node.minimum)
        assertNull(node.maximum)
        logger.verifyNoErrors()
    }

    @Test
    fun `a maximum alone leaves the minimum untouched`() {
        // Given a property declaration with a maximum only:
        val property = ksProperty(annotations = listOf(schemaAnnotation("SchemaMaximum", "value" to 5.0)))

        // And an integer node:
        val node = PrimitiveNode(PrimitiveType.INTEGER)

        // When processing...
        rule.apply(property, propertyNode(declaration = node))

        // We expect only the maximum to be written, and no errors:
        assertNull(node.minimum)
        assertEquals(5.0, node.maximum)
        logger.verifyNoErrors()
    }

    @Test
    fun `limits override the minimum of unsigned types`() {
        // Given a property declaration with a negative minimum:
        val property = ksProperty(annotations = listOf(schemaAnnotation("SchemaMinimum", "value" to -5.0)))

        // And an integer node that starts at 0, like unsigned types do:
        val node = PrimitiveNode(PrimitiveType.INTEGER).apply { minimum = 0.0 }

        // When processing...
        rule.apply(property, propertyNode(declaration = node))

        // We expect the annotation to replace the starting minimum, with no errors:
        assertEquals(-5.0, node.minimum)
        logger.verifyNoErrors()
    }

    @Test
    fun `equal limits are valid`() {
        // Given a property declaration whose minimum equals its maximum:
        val property = ksProperty(
            annotations = listOf(
                schemaAnnotation("SchemaMinimum", "value" to 3.0),
                schemaAnnotation("SchemaMaximum", "value" to 3.0),
            )
        )

        // When processing it against an integer node...
        rule.apply(property, propertyNode(declaration = PrimitiveNode(PrimitiveType.INTEGER)))

        // We expect no errors:
        logger.verifyNoErrors()
    }
}
