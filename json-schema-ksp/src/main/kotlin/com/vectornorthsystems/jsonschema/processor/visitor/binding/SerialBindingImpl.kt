package com.vectornorthsystems.jsonschema.processor.visitor.binding

import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.SchemaRequired
import com.vectornorthsystems.jsonschema.processor.visitor.annotation
import com.vectornorthsystems.jsonschema.processor.visitor.shouldBeExcluded

internal class SerialBindingImpl(
//    library: SerializationLibrary,
) : SerialBinding {
    override fun property(
        property: KSPropertyDeclaration,
        hasNoDefault: Boolean
    ): SerialProperty {
        return SerialProperty(
            // TODO: Libraries change name here
            name = property.simpleName.asString(),
            excluded = property.shouldBeExcluded,
            required = hasNoDefault || property.annotation<SchemaRequired>() != null
        )
    }

}