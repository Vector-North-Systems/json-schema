package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Handler

/**
 * Known library types, for which the most common serialization representation doesn't match the fields.
 */
internal object LibraryTypeHandler : Handler<KSType, TypeShape> {
    override fun process(value: KSType): TypeShape {
        return TypeShape.Unsupported(
            "library types like ${value.declaration.qualifiedName?.asString() ?: value} aren't supported yet"
        )
    }
}
