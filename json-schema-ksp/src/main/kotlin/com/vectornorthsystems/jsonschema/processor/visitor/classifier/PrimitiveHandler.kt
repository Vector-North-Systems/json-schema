package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSType
import com.vectornorthsystems.jsonschema.processor.PrimitiveType
import com.vectornorthsystems.jsonschema.processor.visitor.*
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Handler

/**
 * Describes primitive types, including primitive arrays.
 */
internal object PrimitiveHandler : Handler<KSType, TypeShape> {

    /**
     * Tells whether [type] is a known primitive type.
     */
    fun canHandle(type: KSType): Boolean = type.declaration.qualifiedName?.asString() in shapes

    override fun process(value: KSType): TypeShape =
        shapes.getValue(value.declaration.qualifiedName!!.asString()).invoke()

    /**
     * The shape of each known primitive type, by qualified name.
     */
    private val shapes: Map<String, () -> TypeShape> = buildMap {
        knownIntegerTypes.forEach { put(it, ::integerShape) }
        knownUnsignedTypes.forEach { put(it, ::unsignedIntegerShape) }
        knownNumberTypes.forEach { put(it, ::numberShape) }
        knownBooleanTypes.forEach { put(it, ::booleanShape) }
        knownStringTypes.forEach { put(it, ::stringShape) }
        knownPrimitiveArrayTypes.keys.forEach { put(it, primitiveCollection(it)) }
    }

    private fun integerShape() = TypeShape.Primitive(PrimitiveType.INTEGER)

    private fun unsignedIntegerShape() = TypeShape.Primitive(PrimitiveType.INTEGER, minimum = 0.0)

    private fun numberShape() = TypeShape.Primitive(PrimitiveType.NUMBER)

    private fun booleanShape() = TypeShape.Primitive(PrimitiveType.BOOLEAN)

    private fun stringShape() = TypeShape.Primitive(PrimitiveType.STRING)

    private fun primitiveCollection(string: String): () -> TypeShape = { TypeShape.PrimitiveCollection(string) }
}
