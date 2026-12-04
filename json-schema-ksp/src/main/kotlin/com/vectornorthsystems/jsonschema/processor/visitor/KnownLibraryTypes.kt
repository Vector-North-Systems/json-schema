package com.vectornorthsystems.jsonschema.processor.visitor

internal object KnownLibraryTypes {

    private val knownLibraryPackagesPrefixes = listOf("kotlin.", "kotlinx.", "java.", "javax.")

    /**
     * Library classes whose fields match how kotlinx.serialization encodes them, so they're described like any other
     * class.
     */
    private val describedByTheirFields = setOf(
        "kotlin.Pair",
        "kotlin.Triple",
        "kotlin.Unit",
    )

    /**
     * Returns true if [qualifiedName] is in one of the [knownLibraryPackagesPrefixes] and isn't one of the
     * [describedByTheirFields] classes. Returns false for a null name, e.g. a local or anonymous class.
     */
    fun matchesAny(qualifiedName: String?): Boolean {
        return !(qualifiedName == null || qualifiedName in describedByTheirFields) && knownLibraryPackagesPrefixes.any { prefix ->
            qualifiedName.startsWith(
                prefix
            )
        }
    }
}
