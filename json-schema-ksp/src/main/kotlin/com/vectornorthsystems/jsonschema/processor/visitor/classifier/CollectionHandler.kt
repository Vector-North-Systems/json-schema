package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Handler

/**
 * Describes an array or collection by its element type.
 */
internal object CollectionHandler : Handler<KSType, TypeShape> {
    override fun process(value: KSType): TypeShape {
        return value.arguments.firstOrNull()?.type?.resolve()
            ?.let { TypeShape.Collection(it) }
            ?: TypeShape.Unsupported("cannot resolve the element type of $value")
    }
}
