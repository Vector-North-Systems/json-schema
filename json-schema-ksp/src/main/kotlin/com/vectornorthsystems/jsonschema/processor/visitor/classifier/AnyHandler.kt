package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Handler

/**
 * Any could be anything, so it can't be described.
 */
internal object AnyHandler : Handler<KSType, TypeShape> {
    override fun process(value: KSType): TypeShape {
        return TypeShape.Unsupported("Any could be anything; use a concrete type")
    }
}
