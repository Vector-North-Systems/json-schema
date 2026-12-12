package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.SchemaMaximum
import com.vectornorthsystems.jsonschema.SchemaMinimum
import com.vectornorthsystems.jsonschema.processor.PrimitiveType
import com.vectornorthsystems.jsonschema.processor.node.PrimitiveNode
import com.vectornorthsystems.jsonschema.processor.node.PropertyNode
import com.vectornorthsystems.jsonschema.processor.visitor.annotation
import com.vectornorthsystems.jsonschema.processor.visitor.argument

/**
 * Applies range related rules.
 */
internal class RangeAnnotations(
    val logger: KSPLogger,
) : AnnotationRule {

    override fun apply(
        property: KSPropertyDeclaration,
        propertyNode: PropertyNode
    ) {
        val propertyTypeSchema = propertyNode.declaration
        val minimum = property.annotation<SchemaMinimum>()?.argument("value") as? Double
        val maximum = property.annotation<SchemaMaximum>()?.argument("value") as? Double
        if (minimum != null && !minimum.isFinite()) {
            logger.error("@SchemaMinimum must be finite, found $minimum", property)
        }
        if (maximum != null && !maximum.isFinite()) {
            logger.error("@SchemaMaximum must be finite, found $maximum", property)
        }
        if (minimum != null || maximum != null) {
            if (propertyTypeSchema is PrimitiveNode && propertyTypeSchema.type in listOf(
                    PrimitiveType.INTEGER,
                    PrimitiveType.NUMBER
                )
            ) {
                // Annotations override the minimum of 0 that unsigned types start with.
                minimum?.let { propertyTypeSchema.minimum = it }
                maximum?.let { propertyTypeSchema.maximum = it }
            } else {
                logger.error("@SchemaMinimum and @SchemaMaximum only apply to number properties", property)
            }
            if (minimum != null && maximum != null && minimum > maximum) {
                logger.error("@SchemaMinimum($minimum) is greater than @SchemaMaximum($maximum)", property)
            }
        }
    }
}

