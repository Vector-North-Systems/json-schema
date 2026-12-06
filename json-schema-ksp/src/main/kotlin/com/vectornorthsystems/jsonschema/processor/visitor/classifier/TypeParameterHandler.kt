package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeParameter
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Handler

internal object TypeParameterHandler : Handler<KSType, TypeShape> {
    override fun process(value: KSType): TypeShape {
        val declaration = value.declaration as KSTypeParameter

        return TypeShape.Unsupported(
            "The type parameter ${declaration.name.asString()} has no type argument to describe; use a concrete type."
        )
    }
}
