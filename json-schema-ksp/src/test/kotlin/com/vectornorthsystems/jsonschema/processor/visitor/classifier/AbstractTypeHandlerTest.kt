package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeTypeOf
import io.mockk.every
import io.mockk.mockk
import kotlin.test.Test

class AbstractTypeHandlerTest {

    @Test
    fun `always returns unsupported`() {
        // Given an AbstractTypeHandler, whenever processing...
        val value = mockk<KSType>().also { every { it.toString() } returns "FruitClass" }
        val result = AbstractTypeHandler.process(value)
        // Always returns unsupported type.
        result.shouldBeTypeOf<TypeShape.Unsupported>()

        result.reason shouldBe "interfaces, sealed and abstract classes like FruitClass aren't supported yet"
    }
}