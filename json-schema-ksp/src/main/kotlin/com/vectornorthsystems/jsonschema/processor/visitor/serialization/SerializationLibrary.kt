package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.processor.visitor.annotation
import com.vectornorthsystems.jsonschema.processor.visitor.constructorParameter

/**
 * Models the effect of a serialization library's annotations on properties.
 *
 * Libraries are recognized by the qualified names of their annotations, so the processor doesn't depend on them.
 */
internal interface SerializationLibrary {
    /**
     * The library display name, for error messages.
     */
    val displayName: String

    /**
     * The serial name, i.e.: the name that should be used in the schema. Null if the library doesn't rename it.
     * @param annotated The annotated property.
     */
    fun serialName(annotated: KSAnnotated): String?

    /**
     * Whether the property should be ignored.
     * @param annotated The annotated property.
     */
    fun isIgnored(annotated: KSAnnotated): Boolean = false

    /**
     * Whether the property is required.
     * @param annotated The annotated property.
     */
    fun isRequired(annotated: KSAnnotated): Boolean = false

    /**
     * Why this library writes the entries of [enum] as something other than their names, such as the value of a
     * member, which the schema can't describe since it's only known at runtime.
     *
     * @param enum The enum class.
     * @return The reason, null if the library writes each entry as its (serial) name.
     */
    fun customEnumValues(enum: KSClassDeclaration): String? = null
}

/**
 * The annotation named [qualifiedName] on this declaration
 * For a property declared in the primary constructor, its parameter.
 * This handles scenarios where Kotlin puts annotations that can target parameters, such as Jackson's `@JsonProperty`.
 *
 * @param qualifiedName The fully qualified name of the annotation.
 * @return The annotation, null if not found.
 */
internal fun KSAnnotated.serialAnnotation(qualifiedName: String): KSAnnotation? =
    annotation(qualifiedName) ?: (this as? KSPropertyDeclaration)?.constructorParameter?.annotation(qualifiedName)
