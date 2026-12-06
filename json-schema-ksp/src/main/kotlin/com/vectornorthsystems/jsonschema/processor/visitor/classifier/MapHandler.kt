package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Handler

/**
 * A map is an object whose keys aren't known up front, so its values are described by additionalProperties.
 */
internal object MapHandler : Handler<KSType, TypeShape> {
    override fun process(value: KSType): TypeShape {
        val keyType = value.arguments.getOrNull(0)?.type?.resolve()
        val valueType = value.arguments.getOrNull(1)?.type?.resolve()

        return if (keyType == null || valueType == null) {
            TypeShape.Unsupported("cannot resolve the key and value types of $value")
        } else {
            TypeShape.MapOf(key = keyType, value = valueType)
        }
    }
}
