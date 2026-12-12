package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.SchemaFormat
import com.vectornorthsystems.jsonschema.processor.PrimitiveType
import com.vectornorthsystems.jsonschema.processor.node.PrimitiveNode
import com.vectornorthsystems.jsonschema.processor.node.PropertyNode
import com.vectornorthsystems.jsonschema.processor.visitor.annotation
import com.vectornorthsystems.jsonschema.processor.visitor.enumArgument
import com.vectornorthsystems.jsonschema.processor.writer.StringProperties

/**
 * Applies rules that add formatting options to the schema.
 */
internal class FormatAnnotations(
    val logger: KSPLogger,
) : AnnotationRule {

    override fun apply(
        property: KSPropertyDeclaration,
        propertyNode: PropertyNode
    ) {
        property.annotation<SchemaFormat>()?.let { annotation ->

            val propertyTypeSchema = propertyNode.declaration
            if (propertyTypeSchema is PrimitiveNode && propertyTypeSchema.type == PrimitiveType.STRING && propertyTypeSchema.enum == null) {
                propertyTypeSchema.format = annotation.enumArgument<SchemaFormat.Format>(StringProperties.FORMAT)?.value
            } else {
                logger.error("@SchemaFormat only applies to String properties", property)
            }
        }
    }
}

