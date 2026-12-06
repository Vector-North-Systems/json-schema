package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Handler
import com.vectornorthsystems.jsonschema.processor.visitor.enumEntries

/**
 * Describes an enum class by its entry names.
 */
internal object EnumHandler : Handler<KSType, TypeShape> {
    override fun process(value: KSType): TypeShape {
        return TypeShape.EnumOf((value.declaration as KSClassDeclaration).enumEntries())
    }
}
