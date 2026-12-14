package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.google.devtools.ksp.symbol.KSAnnotated
import com.vectornorthsystems.jsonschema.processor.visitor.argument

/**
 * Moshi: `@Json(name = ...)` renames a property, and `@Json(ignore = true)` leaves it out.
 */
internal object MoshiLibrary : SerializationLibrary {
    private const val JSON = "com.squareup.moshi.Json"

    /**
     * The default of `@Json(name)`, `Json.UNSET_NAME`, which keeps the property's own name.
     */
    private const val UNSET_NAME = "\u0000"

    override val displayName = "Moshi"

    override fun serialName(annotated: KSAnnotated) =
        (annotated.serialAnnotation(JSON)?.argument("name") as? String)?.takeUnless { it == UNSET_NAME }

    override fun isIgnored(annotated: KSAnnotated) =
        annotated.serialAnnotation(JSON)?.argument("ignore") == true
}
