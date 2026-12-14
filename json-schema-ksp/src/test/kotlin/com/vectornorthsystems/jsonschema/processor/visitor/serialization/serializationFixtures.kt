package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksClassDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksParameter
import com.vectornorthsystems.jsonschema.processor.doubles.ksProperty
import io.mockk.every
import io.mockk.mockk

/*
 * Helpers shared by the serialization library tests.
 */

/**
 * A property with [annotations], declared in the class's body.
 */
internal fun bodyProperty(vararg annotations: KSAnnotation): KSPropertyDeclaration =
    ksProperty(name = "value", annotations = annotations.toList())

/**
 * A property declared in the primary constructor, `class A(val value: ...)`, where Kotlin put [parameterAnnotations]
 * on the parameter instead of the property.
 */
internal fun constructorProperty(vararg parameterAnnotations: KSAnnotation): KSPropertyDeclaration {
    val parameter = ksParameter("value", hasDefault = false, annotations = parameterAnnotations.toList())
    val parent = ksClassDeclaration().also { declaration ->
        every { declaration.primaryConstructor } returns mockk { every { parameters } returns listOf(parameter) }
    }

    return ksProperty(name = "value", parent = parent)
}

/**
 * A library that gives the same answers for every property.
 */
internal class FakeLibrary(
    override val displayName: String = "Fake",
    private val name: String? = null,
    private val ignored: Boolean = false,
    private val required: Boolean = false,
    private val enumValues: String? = null,
) : SerializationLibrary {
    override fun serialName(annotated: KSAnnotated) = name
    override fun isIgnored(annotated: KSAnnotated) = ignored
    override fun isRequired(annotated: KSAnnotated) = required
    override fun customEnumValues(enum: KSClassDeclaration) = enumValues
}
