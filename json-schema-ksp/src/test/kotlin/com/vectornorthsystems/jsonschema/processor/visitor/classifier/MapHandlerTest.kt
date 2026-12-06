package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.vectornorthsystems.jsonschema.processor.doubles.ksType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class MapHandlerTest {

    private val string = ksType("kotlin.String")
    private val int = ksType("kotlin.Int")

    @Test
    fun `a map is described by its key and value types`() {
        // Given a map from strings to integers:
        val type = ksType("kotlin.collections.Map", string, int)

        // When processing...
        val result = MapHandler.process(type)

        // We expect a map of the key and value types.
        result shouldBe TypeShape.MapOf(key = string, value = int)
    }

    @Test
    fun `a map without type arguments is unsupported`() {
        // Given a map without type arguments:
        val type = ksType("kotlin.collections.Map")

        // When processing...
        val result = MapHandler.process(type)

        // We expect it to be unsupported, since neither type can be resolved.
        result shouldBe TypeShape.Unsupported("cannot resolve the key and value types of $type")
    }

    @Test
    fun `a map with only a key type is unsupported`() {
        // Given a map with a key type but no value type:
        val type = ksType("kotlin.collections.Map", string)

        // When processing...
        val result = MapHandler.process(type)

        // We expect it to be unsupported, since the value type can't be resolved.
        result shouldBe TypeShape.Unsupported("cannot resolve the key and value types of $type")
    }

    @Test
    fun `a map with a star projected key or value is unsupported`() {
        // Given a map with a star projected value, and one with a star projected key:
        val types = listOf(
            ksType("kotlin.collections.Map", string, null),
            ksType("kotlin.collections.Map", null, string),
        )

        // When processing both...
        val results = types.map { MapHandler.process(it) }

        // We expect both to be unsupported.
        results shouldBe types.map { TypeShape.Unsupported("cannot resolve the key and value types of $it") }
    }
}
