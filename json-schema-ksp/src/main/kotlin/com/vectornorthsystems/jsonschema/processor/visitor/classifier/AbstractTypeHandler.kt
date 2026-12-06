package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Handler

/**
 * Interfaces, sealed and abstract classes are polymorphic, which isn't supported yet.
 */
internal object AbstractTypeHandler : Handler<KSType, TypeShape> {
    override fun process(value: KSType): TypeShape {
        return TypeShape.Unsupported("interfaces, sealed and abstract classes like $value aren't supported yet")
    }
}
