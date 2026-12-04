package com.vectornorthsystems.fixtures

import com.vectornorthsystems.jsonschema.SchemaRoot
import com.vectornorthsystems.jsonschema.SchemaTarget

/**
 * Maps are handled as additionalProperties.
 * Gemini: Supported
 * OpenAi: Not Supported
 */
@SchemaRoot(targets = [SchemaTarget.GEMINI])
data class Additional(
    val labels: Map<String, String> = emptyMap(),
    val series: MutableMap<String, List<Int>> = mutableMapOf(),
    val parts: Map<String, Quantity> = emptyMap(),
)
/**
 * Concrete maps are handled as additionalProperties too. HashMap and LinkedHashMap are type aliases of java.util classes
 * on the JVM.
 * Gemini: Supported
 * OpenAi: Not Supported
 */
@SchemaRoot(targets = [SchemaTarget.GEMINI])
data class ConcreteMaps(
    val hashMap: HashMap<String, String> = hashMapOf(),
    val linkedHashMap: LinkedHashMap<String, Int> = linkedMapOf(),
    val treeMap: java.util.TreeMap<String, Boolean> = java.util.TreeMap(),
    val concurrentHashMap: java.util.concurrent.ConcurrentHashMap<String, Double> =
        java.util.concurrent.ConcurrentHashMap(),
)
