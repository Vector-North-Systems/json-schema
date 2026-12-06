package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeTypeOf
import io.mockk.mockk
import kotlin.test.Test

class AnyHandlerTest {

    @Test
    fun `always returns unsupported`() {
        // Given an AnyHandler, whenever processing...
        val result = AnyHandler.process(mockk())
        // Always returns unsupported type.
        result.shouldBeTypeOf<TypeShape.Unsupported>()

        result.reason shouldBe "Any could be anything; use a concrete type"
    }
}