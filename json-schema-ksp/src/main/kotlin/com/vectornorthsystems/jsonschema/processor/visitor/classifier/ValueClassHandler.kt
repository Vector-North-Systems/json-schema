package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Handler

/**
 * Value classes are serialized as their underlying value, so they're described by its type.
 */
internal object ValueClassHandler : Handler<KSType, TypeShape> {
    override fun process(value: KSType): TypeShape {
        return (value.declaration as KSClassDeclaration).getAllProperties().firstOrNull { it.hasBackingField }
            ?.let { TypeShape.Value(it.asMemberOf(value.makeNotNullable())) }
            ?: TypeShape.Unsupported("cannot find the underlying value of $value")
    }
}
