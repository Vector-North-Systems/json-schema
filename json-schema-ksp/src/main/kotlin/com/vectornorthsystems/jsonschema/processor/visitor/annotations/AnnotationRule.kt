package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.processor.node.PropertyNode

/**
 * Applies each rule, in order, to every property.
 */
internal fun interface AnnotationRule {
    /**
     * Applies an annotation rule.
     *
     * @param property The annotated property.
     * @param propertyNode The property node receiving the annotation value.
     */
    fun apply(property: KSPropertyDeclaration, propertyNode: PropertyNode)
}