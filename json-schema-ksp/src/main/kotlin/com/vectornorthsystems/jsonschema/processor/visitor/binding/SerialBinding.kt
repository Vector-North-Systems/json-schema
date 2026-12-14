package com.vectornorthsystems.jsonschema.processor.visitor.binding

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration

/**
 * Binds a property to its serial representation.
 */
internal interface SerialBinding {
    /**
     * Returns a serial property.
     * @param property The declaration.
     * @param hasNoDefault Whether the containing type's constructor takes the property without a default, so a decoder
     *  needs it in the JSON. Such properties are required, as are the ones marked with
     *  [com.vectornorthsystems.jsonschema.SchemaRequired] or required by a serialization library.
     */
    fun property(property: KSPropertyDeclaration, hasNoDefault: Boolean): SerialProperty

    /**
     * Returns the enum name.
     * @param entry The enum declaration.
     * @return The name, based on the libraries first, otherwise in the serialization libraries in use.
     */
    fun enumEntryName(entry: KSClassDeclaration): String

    /**
     * Why the entries of [enum] aren't written as their names, so the schema can't list them.
     * @param enum The enum class.
     * @return The reason, null if each entry is written as its name.
     */
    fun customEnumValues(enum: KSClassDeclaration): String?
}
