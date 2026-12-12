package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.processor.node.PropertyNode

/**
 * Applies a set of rules, in order, to every property.
 */
internal class CompositeAnnotationRule(
    vararg rules: AnnotationRule
) : AnnotationRule {

    /**
     * The rules, in the order they're applied.
     */
    val rules: List<AnnotationRule> = rules.toList()

    /**
     * Applies an annotation rule.
     *
     * @param property The annotated property.
     * @param propertyNode The property node receiving the annotation value.
     */
    override fun apply(
        property: KSPropertyDeclaration,
        propertyNode: PropertyNode
    ) {
        rules.forEach { it.apply(property, propertyNode) }
    }
}