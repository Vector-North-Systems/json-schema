package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Handler

/**
 * Types whose declaration isn't a class can't be described.
 */
internal object NonClassHandler : Handler<KSType, TypeShape> {
    override fun process(value: KSType): TypeShape {
        return TypeShape.Unsupported("$value isn't a class")
    }
}
