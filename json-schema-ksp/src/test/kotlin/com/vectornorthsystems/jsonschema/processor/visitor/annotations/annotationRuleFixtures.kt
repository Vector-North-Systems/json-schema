package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.processor.PrimitiveType
import com.vectornorthsystems.jsonschema.processor.doubles.ksAnnotation
import com.vectornorthsystems.jsonschema.processor.doubles.ksProperty
import com.vectornorthsystems.jsonschema.processor.node.Node
import com.vectornorthsystems.jsonschema.processor.node.PrimitiveNode
import com.vectornorthsystems.jsonschema.processor.node.PropertyNode
import io.mockk.mockk
import io.mockk.verify

/*
 * Helpers shared by the annotation rule tests.
 */

private const val PACKAGE = "com.vectornorthsystems.jsonschema"

/**
 * One of this library's annotations by simple name, e.g. `schemaAnnotation("SchemaTitle", "text" to "A title")`.
 */
internal fun schemaAnnotation(name: String, vararg arguments: Pair<String, Any?>) =
    ksAnnotation("$PACKAGE.$name", mapOf(*arguments))

/**
 * A property node whose type is [declaration].
 */
internal fun propertyNode(declaration: Node = PrimitiveNode(PrimitiveType.STRING)) =
    PropertyNode("test", declaration = declaration, source = mockk(relaxed = true), required = false)

/**
 * A property with annotations that no rule reads.
 */
internal fun unannotated(): KSPropertyDeclaration = ksProperty(
    annotations = listOf(ksAnnotation("kotlinx.serialization.Serializable"), ksAnnotation("kotlin.jvm.JvmInline"))
)

/**
 * Verifies that no error was logged.
 */
internal fun KSPLogger.verifyNoErrors() = verify(exactly = 0) { error(any(), any()) }
