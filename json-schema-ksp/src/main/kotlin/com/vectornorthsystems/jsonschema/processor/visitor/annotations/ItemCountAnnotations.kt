package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.SchemaMaxItems
import com.vectornorthsystems.jsonschema.SchemaMinItems
import com.vectornorthsystems.jsonschema.processor.node.ArrayNode
import com.vectornorthsystems.jsonschema.processor.node.PropertyNode
import com.vectornorthsystems.jsonschema.processor.visitor.annotation
import com.vectornorthsystems.jsonschema.processor.visitor.argument

/**
 * Applies numeric limit rules.
 */
internal class ItemCountAnnotations(
    val logger: KSPLogger,
) : AnnotationRule {

    override fun apply(
        property: KSPropertyDeclaration,
        propertyNode: PropertyNode
    ) {
        val minItems = property.annotation<SchemaMinItems>()?.argument("value") as? Int
        val maxItems = property.annotation<SchemaMaxItems>()?.argument("value") as? Int

        if (minItems != null || maxItems != null) {
            val propertyTypeSchema = propertyNode.declaration
            if (propertyTypeSchema is ArrayNode) {
                propertyTypeSchema.minItems = minItems
                propertyTypeSchema.maxItems = maxItems
            } else {
                logger.error(
                    "@SchemaMinItems and @SchemaMaxItems only apply to collection properties",
                    property
                )
            }

            if (minItems != null && minItems < 0) {
                logger.error("@SchemaMinItems($minItems) can't be negative", property)
            }
            if (maxItems != null && maxItems < 0) {
                logger.error("@SchemaMaxItems($maxItems) can't be negative", property)
            }
            if (minItems != null && maxItems != null && minItems > maxItems) {
                logger.error("@SchemaMinItems($minItems) is greater than @SchemaMaxItems($maxItems)", property)
            }
        }
    }
}

