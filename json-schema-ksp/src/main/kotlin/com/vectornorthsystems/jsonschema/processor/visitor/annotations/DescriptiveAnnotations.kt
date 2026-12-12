package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.SchemaDescription
import com.vectornorthsystems.jsonschema.SchemaTitle
import com.vectornorthsystems.jsonschema.processor.node.PropertyNode
import com.vectornorthsystems.jsonschema.processor.visitor.annotation
import com.vectornorthsystems.jsonschema.processor.visitor.argument

/**
 * Applies rules that help describe the result in the schema.
 */
internal class DescriptiveAnnotations : AnnotationRule {

    override fun apply(
        property: KSPropertyDeclaration,
        propertyNode: PropertyNode
    ) {
        propertyNode.title = property.annotation<SchemaTitle>()?.argument("text") as? String
        propertyNode.description = property.annotation<SchemaDescription>()?.argument("text") as? String
    }
}

