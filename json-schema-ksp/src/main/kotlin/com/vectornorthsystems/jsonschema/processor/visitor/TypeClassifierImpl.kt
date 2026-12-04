package com.vectornorthsystems.jsonschema.processor.visitor

import com.google.devtools.ksp.symbol.*
import com.vectornorthsystems.jsonschema.processor.PrimitiveType

internal class TypeClassifierImpl : TypeClassifier {

    override fun classify(type: KSType): TypeShape {
        val declaration = type.declaration
        val qualifiedName = declaration.qualifiedName?.asString()

        return when {
            // Resolve type aliases
            declaration is KSTypeAlias -> TypeShape.Alias(declaration.resolveWith(type.arguments))

            // Type parameters ar not supported.
            declaration is KSTypeParameter -> TypeShape.Unsupported(
                "The type parameter ${declaration.name.asString()} has no type argument to describe; use a concrete type."
            )

            // Primitive types including (primitive type) arrays
            qualifiedName in knownIntegerTypes -> TypeShape.Primitive(PrimitiveType.INTEGER)
            qualifiedName in knownUnsignedTypes -> TypeShape.Primitive(PrimitiveType.INTEGER, minimum = 0.0)
            qualifiedName in knownNumberTypes -> TypeShape.Primitive(PrimitiveType.NUMBER)
            qualifiedName in knownBooleanTypes -> TypeShape.Primitive(PrimitiveType.BOOLEAN)
            qualifiedName in knownStringTypes -> TypeShape.Primitive(PrimitiveType.STRING)
            qualifiedName in knownPrimitiveArrayTypes -> TypeShape.PrimitiveCollection(qualifiedName!!)

            // Enum support
            declaration is KSClassDeclaration && declaration.classKind == ClassKind.ENUM_CLASS ->
                TypeShape.EnumOf(declaration.enumEntries())

            // Array support
            declaration.isArray() -> type.arguments.firstOrNull()?.type?.resolve()
                ?.let { TypeShape.Collection(it) }
                ?: TypeShape.Unsupported("cannot resolve the element type of $type")

            // Additional Properties support
            // A map is an object whose keys aren't known up front, so its values are described by additionalProperties.
            declaration.isMap() -> {
                val keyType = type.arguments.getOrNull(0)?.type?.resolve()
                val valueType = type.arguments.getOrNull(1)?.type?.resolve()

                if (keyType == null || valueType == null) {
                    TypeShape.Unsupported("cannot resolve the key and value types of $type")
                } else {
                    TypeShape.MapOf(key = keyType, value = valueType)
                }
            }

            qualifiedName == "kotlin.Any" -> TypeShape.Unsupported("Any could be anything; use a concrete type")

            // We expect the element to be of a class kind.
            declaration !is KSClassDeclaration -> TypeShape.Unsupported("$type isn't a class")

            declaration.classKind == ClassKind.INTERFACE || Modifier.SEALED in declaration.modifiers ||
                    Modifier.ABSTRACT in declaration.modifiers ->
                TypeShape.Unsupported("interfaces, sealed and abstract classes like $type aren't supported yet")

            // Known library types for which the most common serialization representation doesn't match the fields.
            // Checked before value classes, so that e.g. Duration isn't described by the Long it wraps.
            KnownLibraryTypes.matchesAny(qualifiedName) ->
                TypeShape.Unsupported("library types like $qualifiedName aren't supported yet")

            // Value classes are serialized as their underlying value, so they're described by its type.
            Modifier.VALUE in declaration.modifiers || Modifier.INLINE in declaration.modifiers ->
                declaration.getAllProperties().firstOrNull { it.hasBackingField }
                    ?.let { TypeShape.Value(it.asMemberOf(type.makeNotNullable())) }
                    ?: TypeShape.Unsupported("cannot find the underlying value of $type")

            else -> TypeShape.Object(declaration)
        }
    }

    /**
     * Resolves the type this alias stands for, with the alias's type parameters replaced by the [arguments] of its use,
     * e.g. `ArrayList<String>` is `java.util.ArrayList<String>`, instead of `java.util.ArrayList<E>`.
     * Only type parameters used directly as arguments are replaced, so the `V` in `Map<String, List<V>>` isn't.
     */
    private fun KSTypeAlias.resolveWith(arguments: List<KSTypeArgument>): KSType {
        val target = type.resolve()
        if (typeParameters.isEmpty()) {
            return target
        }

        // This alias' type parameters as string
        val parameterNames = typeParameters.map { it.name.asString() }

        val typeArguments = target.arguments.map { argument ->
            val parameter = argument.type?.resolve()?.declaration as? KSTypeParameter
            val index = parameter?.let { parameterNames.indexOf(it.name.asString()) } ?: -1

            arguments.getOrNull(index) ?: argument
        }

        return target.replace(arguments = typeArguments)
    }
}
