package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.vectornorthsystems.jsonschema.processor.doubles.ksProperty
import io.mockk.mockk
import io.mockk.verifyOrder
import kotlin.test.Test

class CompositeAnnotationRuleTest {

    @Test
    fun `every rule is applied to the same property and node, in order`() {
        // Given a composite of several rules:
        val first = mockk<AnnotationRule>(relaxed = true)
        val second = mockk<AnnotationRule>(relaxed = true)
        val third = mockk<AnnotationRule>(relaxed = true)
        val composite = CompositeAnnotationRule(first, second, third)

        // And a property with its node:
        val property = ksProperty()
        val node = propertyNode()

        // When applying the composite...
        composite.apply(property, node)

        // We expect each rule to get the same property and node, in the order given:
        verifyOrder {
            first.apply(property, node)
            second.apply(property, node)
            third.apply(property, node)
        }
    }
}
