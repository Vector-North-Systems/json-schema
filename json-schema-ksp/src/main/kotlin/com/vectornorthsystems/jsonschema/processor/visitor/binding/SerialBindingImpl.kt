package com.vectornorthsystems.jsonschema.processor.visitor.binding

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.SchemaRequired
import com.vectornorthsystems.jsonschema.processor.visitor.annotation
import com.vectornorthsystems.jsonschema.processor.visitor.serialization.SerializationLibrary
import com.vectornorthsystems.jsonschema.processor.visitor.shouldBeExcluded

/**
 * Binds properties with this library's annotations and the serialization libraries' ones.
 *
 * A property keeps its own name unless a library renames it, and is excluded or required if either says so.
 *
 * @param library The serialization libraries, usually all of them, see
 * [com.vectornorthsystems.jsonschema.processor.visitor.serialization.serializationLibraries].
 */
internal class SerialBindingImpl(
    private val library: SerializationLibrary,
) : SerialBinding {
    override fun property(
        property: KSPropertyDeclaration,
        hasNoDefault: Boolean
    ): SerialProperty {
        return SerialProperty(
            name = library.serialName(property) ?: property.simpleName.asString(),
            excluded = library.isIgnored(property) || property.shouldBeExcluded,
            required = library.isRequired(property) || defaultRequired(hasNoDefault, property)
        )
    }

    override fun enumEntryName(entry: KSClassDeclaration): String {
        return library.serialName(entry) ?: entry.simpleName.asString()
    }

    override fun customEnumValues(enum: KSClassDeclaration): String? = library.customEnumValues(enum)

    private fun defaultRequired(
        hasNoDefault: Boolean,
        property: KSPropertyDeclaration
    ): Boolean = hasNoDefault || property.annotation<SchemaRequired>() != null

}