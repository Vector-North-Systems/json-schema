package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.processor.visitor.annotation
import com.vectornorthsystems.jsonschema.processor.visitor.argument

/**
 * Jackson: `@JsonProperty` renames a property or an enum entry and can make a property required, and `@JsonIgnore`
 * leaves a property out.
 *
 * An enum with a `@JsonValue` member is written as that member's value, which can't be described.
 */
internal object JacksonLibrary : SerializationLibrary {
    private const val JSON_PROPERTY = "com.fasterxml.jackson.annotation.JsonProperty"
    private const val JSON_IGNORE = "com.fasterxml.jackson.annotation.JsonIgnore"
    private const val JSON_VALUE = "com.fasterxml.jackson.annotation.JsonValue"

    /**
     * The default of `@JsonProperty(value)`, `JsonProperty.USE_DEFAULT_NAME`, which keeps the property's own name.
     */
    private const val USE_DEFAULT_NAME = ""

    override val displayName = "Jackson"

    override fun serialName(annotated: KSAnnotated) =
        (annotated.serialAnnotation(JSON_PROPERTY)?.argument("value") as? String)?.takeUnless { it == USE_DEFAULT_NAME }

    /**
     * `@JsonIgnore(false)` cancels an ignore, so only an annotation without a `false` value ignores.
     */
    override fun isIgnored(annotated: KSAnnotated): Boolean {
        val ignore = annotated.serialAnnotation(JSON_IGNORE) ?: return false

        return ignore.argument("value") != false
    }

    override fun isRequired(annotated: KSAnnotated) =
        annotated.serialAnnotation(JSON_PROPERTY)?.argument("required") == true

    /**
     * An enum with a `@JsonValue` property or function is written as its value, e.g. `"active"` for
     * `ACTIVE("active")` in `enum class Status(@get:JsonValue val code: String)`. KSP doesn't give the arguments of
     * the entries, and a function can compute anything, so the values can't be known.
     */
    override fun customEnumValues(enum: KSClassDeclaration): String? {
        val member = enum.declarations.firstOrNull { it.hasJsonValue() } ?: return null

        return "Jackson writes ${enum.simpleName.asString()} as its @JsonValue ${member.simpleName.asString()}, " +
                "whose values can't be known at compile time. Name each entry with @JsonProperty instead"
    }

    /**
     * Whether this member is marked with `@JsonValue`: a function, or a property on itself, its getter (`@get:`) or
     * its constructor parameter. `@JsonValue(false)` turns it off, e.g. to override an inherited one.
     */
    private fun KSDeclaration.hasJsonValue(): Boolean {
        val annotations: List<KSAnnotation> = when (this) {
            is KSPropertyDeclaration -> listOfNotNull(serialAnnotation(JSON_VALUE), getter?.annotation(JSON_VALUE))
            is KSFunctionDeclaration -> listOfNotNull(annotation(JSON_VALUE))
            else -> emptyList()
        }

        return annotations.any { it.argument("value") != false }
    }
}
