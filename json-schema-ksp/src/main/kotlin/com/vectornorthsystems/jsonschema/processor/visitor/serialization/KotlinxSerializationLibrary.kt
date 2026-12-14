package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.google.devtools.ksp.symbol.KSAnnotated
import com.vectornorthsystems.jsonschema.processor.visitor.argument

/**
 * kotlinx.serialization: `@SerialName`, `@Transient` and `@Required`.
 */
internal object KotlinxSerializationLibrary : SerializationLibrary {
    private const val SERIAL_NAME = "kotlinx.serialization.SerialName"
    private const val TRANSIENT = "kotlinx.serialization.Transient"
    private const val REQUIRED = "kotlinx.serialization.Required"

    override val displayName = "kotlinx.serialization"

    override fun serialName(annotated: KSAnnotated) =
        annotated.serialAnnotation(SERIAL_NAME)?.argument("value") as? String

    override fun isIgnored(annotated: KSAnnotated) =
        annotated.serialAnnotation(TRANSIENT) != null

    override fun isRequired(annotated: KSAnnotated) =
        annotated.serialAnnotation(REQUIRED) != null
}
