package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration

/**
 * The libraries together, since any of them may annotate a property.
 *
 * A property is ignored or required if any library says so. Libraries that rename a property must agree on the name;
 * otherwise it's an error, since the schema can only follow one of them.
 *
 * @param logger Reports names the libraries disagree on.
 */
internal class CompositeSerializationLibrary(
    private val logger: KSPLogger,
    vararg libraries: SerializationLibrary
) : SerializationLibrary {

    /**
     * The libraries, in the order they're asked.
     */
    val libraries: List<SerializationLibrary> = libraries.toList()

    override val displayName = this.libraries.joinToString { it.displayName }

    override fun serialName(annotated: KSAnnotated): String? {
        val names = libraries.mapNotNull { library -> library.serialName(annotated)?.let { library to it } }

        if (names.map { (_, name) -> name }.hasDifferentValues()) {
            val opinions = names.joinToString { (library, name) -> "${library.displayName} names it '$name'" }
            logger.error("Serialization libraries disagree on the name of this property: $opinions", annotated)

            return null
        }

        return names.firstOrNull()?.second
    }

    override fun isIgnored(annotated: KSAnnotated): Boolean = libraries.any { it.isIgnored(annotated) }

    override fun isRequired(annotated: KSAnnotated): Boolean = libraries.any { it.isRequired(annotated) }

    override fun customEnumValues(enum: KSClassDeclaration): String? =
        libraries.firstNotNullOfOrNull { it.customEnumValues(enum) }
}

private fun List<String>.hasDifferentValues(): Boolean = distinct().size > 1

