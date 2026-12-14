package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.google.devtools.ksp.symbol.KSAnnotated
import com.vectornorthsystems.jsonschema.processor.visitor.argument

/**
 * Gson: `@SerializedName` renames a property. Its `alternate` names are only read, so the schema uses the main one.
 *
 * `@Expose` isn't read: whether it leaves properties out depends on how the `Gson` instance is built.
 */
internal object GsonLibrary : SerializationLibrary {
    private const val SERIALIZED_NAME = "com.google.gson.annotations.SerializedName"

    override val displayName = "Gson"

    override fun serialName(annotated: KSAnnotated) =
        annotated.serialAnnotation(SERIALIZED_NAME)?.argument("value") as? String
}
