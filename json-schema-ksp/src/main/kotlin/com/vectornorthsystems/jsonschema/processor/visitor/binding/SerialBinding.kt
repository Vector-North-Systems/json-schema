package com.vectornorthsystems.jsonschema.processor.visitor.binding

import com.google.devtools.ksp.symbol.KSPropertyDeclaration

/**
 * Binds a property to its serial representation.
 */
internal interface SerialBinding {
    /**
     * Returns a serial property.
     * @param property The declaration.
     * @param hasNoDefault Whether the containing type's constructor takes the property without a default, so a decoder
     *  needs it in the JSON. Such properties are required, as are the ones marked with [SchemaRequired].
     */
    fun property(property: KSPropertyDeclaration, hasNoDefault: Boolean): SerialProperty
}
