package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import kotlin.test.Test

class NonClassHandlerTest {

    @Test
    fun `always returns unsupported, naming the type`() {
        // Given a type whose declaration isn't a class:
        val type = mockk<KSType>().also { every { it.toString() } returns "describe" }

        // When processing...
        val result = NonClassHandler.process(type)

        // We expect it to be unsupported, naming the type.
        result shouldBe TypeShape.Unsupported("describe isn't a class")
    }
}
