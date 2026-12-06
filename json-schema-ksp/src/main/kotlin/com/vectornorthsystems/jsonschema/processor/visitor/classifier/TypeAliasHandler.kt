package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeAlias
import com.google.devtools.ksp.symbol.KSTypeArgument
import com.google.devtools.ksp.symbol.KSTypeParameter
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Handler

internal object TypeAliasHandler : Handler<KSType, TypeShape> {
    override fun process(value: KSType): TypeShape {

        val declaration = value.declaration
        return TypeShape.Alias((declaration as KSTypeAlias).resolveWith(value.arguments))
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
