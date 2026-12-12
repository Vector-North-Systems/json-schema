package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals

class AnnotationRulesTest {

    @Test
    fun `the annotation rules include each rule once`() {
        // Given the expected rules:
        val expected = listOf(
            DescriptiveAnnotations::class,
            FormatAnnotations::class,
            ItemCountAnnotations::class,
            RangeAnnotations::class,
        )

        // When building the annotation rules...
        val rules = annotationRules(mockk(relaxed = true)).rules

        // We expect each one exactly once, in any order, since no rule depends on another:
        assertEquals(
            expected.map { it.simpleName }.sortedBy { it },
            rules.map { it::class.simpleName }.sortedBy { it }
        )
    }
}
