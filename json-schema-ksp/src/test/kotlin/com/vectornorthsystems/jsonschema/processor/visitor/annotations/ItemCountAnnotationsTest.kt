package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.google.devtools.ksp.processing.KSPLogger
import com.vectornorthsystems.jsonschema.processor.PrimitiveType
import com.vectornorthsystems.jsonschema.processor.doubles.ksProperty
import com.vectornorthsystems.jsonschema.processor.node.ArrayNode
import com.vectornorthsystems.jsonschema.processor.node.PrimitiveNode
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ItemCountAnnotationsTest {

    private lateinit var logger: KSPLogger
    private lateinit var rule: ItemCountAnnotations

    @BeforeTest
    fun before() {
        logger = mockk(relaxed = true)
        rule = ItemCountAnnotations(logger)
    }

    private fun arrayNode() = ArrayNode(PrimitiveNode(PrimitiveType.STRING))

    @Test
    fun `item limits on a non-array property are an error`() {
        // Given a property declaration with a minimum and a maximum number of items:
        val property = ksProperty(
            annotations = listOf(
                schemaAnnotation("SchemaMinItems", "value" to 1),
                schemaAnnotation("SchemaMaxItems", "value" to 5),
            )
        )

        // When processing it against a string node...
        rule.apply(property, propertyNode(declaration = PrimitiveNode(PrimitiveType.STRING)))

        // We expect the error to be logged:
        verify {
            logger.error(
                "@SchemaMinItems and @SchemaMaxItems only apply to collection properties",
                property
            )
        }
    }

    @Test
    fun `a negative minimum number of items is an error`() {
        // Given a property declaration with a negative minimum number of items:
        val property = ksProperty(annotations = listOf(schemaAnnotation("SchemaMinItems", "value" to -1)))

        // When processing it against an array node...
        rule.apply(property, propertyNode(declaration = arrayNode()))

        // We expect the error to be logged:
        verify { logger.error("@SchemaMinItems(-1) can't be negative", property) }
    }

    @Test
    fun `a negative maximum number of items is an error`() {
        // Given a property declaration with a negative maximum number of items:
        val property = ksProperty(annotations = listOf(schemaAnnotation("SchemaMaxItems", "value" to -1)))

        // When processing it against an array node...
        rule.apply(property, propertyNode(declaration = arrayNode()))

        // We expect the error to be logged:
        verify { logger.error("@SchemaMaxItems(-1) can't be negative", property) }
    }

    @Test
    fun `a minimum number of items greater than the maximum is an error`() {
        // Given a property declaration whose minimum number of items is above its maximum:
        val property = ksProperty(
            annotations = listOf(
                schemaAnnotation("SchemaMinItems", "value" to 5),
                schemaAnnotation("SchemaMaxItems", "value" to 2),
            )
        )

        // When processing it against an array node...
        rule.apply(property, propertyNode(declaration = arrayNode()))

        // We expect the error to be logged:
        verify { logger.error("@SchemaMinItems(5) is greater than @SchemaMaxItems(2)", property) }
    }

    @Test
    fun `array properties without annotations are left untouched`() {
        // Given a property declaration without item annotations:
        val property = unannotated()

        // And an array node:
        val node = arrayNode()

        // When processing...
        rule.apply(property, propertyNode(declaration = node))

        // We expect nothing to be written to the node, and no errors:
        assertNull(node.minItems)
        assertNull(node.maxItems)
        logger.verifyNoErrors()
    }

    @Test
    fun `item limits are written to the array node`() {
        // Given a property declaration with a minimum and a maximum number of items:
        val property = ksProperty(
            annotations = listOf(
                schemaAnnotation("SchemaMinItems", "value" to 1),
                schemaAnnotation("SchemaMaxItems", "value" to 5),
            )
        )

        // And an array node:
        val node = arrayNode()

        // When processing...
        rule.apply(property, propertyNode(declaration = node))

        // We expect both limits to be written, with no errors:
        assertEquals(1, node.minItems)
        assertEquals(5, node.maxItems)
        logger.verifyNoErrors()
    }

    @Test
    fun `zero items is a valid limit`() {
        // Given a property declaration whose minimum and maximum number of items are both zero:
        val property = ksProperty(
            annotations = listOf(
                schemaAnnotation("SchemaMinItems", "value" to 0),
                schemaAnnotation("SchemaMaxItems", "value" to 0),
            )
        )

        // When processing it against an array node...
        rule.apply(property, propertyNode(declaration = arrayNode()))

        // We expect no errors:
        logger.verifyNoErrors()
    }
}
