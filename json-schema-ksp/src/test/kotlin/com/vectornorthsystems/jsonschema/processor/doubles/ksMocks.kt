package com.vectornorthsystems.jsonschema.processor.doubles

import com.google.devtools.ksp.symbol.*
import io.mockk.every
import io.mockk.mockk


/**
 * Builds and returns a mock [KSName].
 */
fun ksName(value: String): KSName = mockk { every { asString() } returns value }

/**
 * Builds and returns a mock [KSDeclaration].
 *
 * @param qualifiedName Fully qualified name of this declaration, might not exist for some declarations like local declarations.
 */
fun ksDeclaration(qualifiedName: String?): KSDeclaration = mockk {
    every { this@mockk.qualifiedName } returns qualifiedName?.let { ksName(it) }
}

/**
 * Builds and returns a mock [KSClassDeclaration].
 */
fun ksClassDeclaration(
    kind: ClassKind = ClassKind.CLASS,
    modifiers: Set<Modifier> = emptySet(),
    typeParameters: List<KSTypeParameter> = emptyList(),
    simpleName: String = "Test",
    qualifiedName: String = "com.example.$simpleName",
    declarations: List<KSDeclaration> = emptyList(),
    properties: List<KSPropertyDeclaration> = emptyList(),
    annotations: List<KSAnnotation> = emptyList(),
): KSClassDeclaration = mockk {
    every { classKind } returns kind
    every { this@mockk.modifiers } returns modifiers
    every { this@mockk.typeParameters } returns typeParameters
    every { this@mockk.simpleName } returns ksName(simpleName)
    every { this@mockk.qualifiedName } returns ksName(qualifiedName)
    every { this@mockk.declarations } returns declarations.asSequence()
    every { getAllProperties() } returns properties.asSequence()
    every { this@mockk.annotations } returns annotations.asSequence()
}

/**
 * Builds and returns a mock [KSTypeAlias] that stands for [target].
 */
fun ksTypeAlias(
    qualifiedName: String,
    target: KSType,
    typeParameters: List<KSTypeParameter> = emptyList(),
): KSTypeAlias = mockk {
    every { this@mockk.qualifiedName } returns ksName(qualifiedName)
    every { type.resolve() } returns target
    every { this@mockk.typeParameters } returns typeParameters
}

/**
 * Builds and returns a mock [KSTypeParameter], which has no qualified name.
 */
fun ksTypeParameter(parameterName: String): KSTypeParameter = mockk {
    every { qualifiedName } returns null
    every { name } returns ksName(parameterName)
}

/**
 * Builds and returns a mock [KSAnnotation], with the given [arguments] by name.
 */
fun ksAnnotation(qualifiedName: String, arguments: Map<String, Any?> = emptyMap()): KSAnnotation = mockk {
    every { shortName } returns ksName(qualifiedName.substringAfterLast('.'))
    every { annotationType.resolve().declaration } returns ksDeclaration(qualifiedName)
    every { this@mockk.arguments } returns arguments.map { (argumentName, argumentValue) ->
        mockk<KSValueArgument> {
            every { name } returns ksName(argumentName)
            every { value } returns argumentValue
        }
    }
}

/**
 * Builds and returns a mock [KSType].
 *
 * @param qualifiedName Fully qualified name of this declaration, might not exist for some declarations like local declarations.
 * @param arguments Type arguments to the type, if any.
 * @param nullable Whether the type is nullable.
 */
fun ksType(qualifiedName: String, vararg arguments: KSType?, nullable: Boolean = false): KSType =
    ksType(ksDeclaration(qualifiedName), *arguments, nullable = nullable)

/**
 * Builds and returns a mock [KSType] of the given [declaration].
 *
 * @param declaration The declaration that generates this type.
 * @param arguments Type arguments to the type, if any.
 * @param nullable Whether the type is nullable.
 */
fun ksType(declaration: KSDeclaration, vararg arguments: KSType?, nullable: Boolean = false): KSType = mockk {
    every { this@mockk.declaration } returns declaration
    every { isMarkedNullable } returns nullable
    every { makeNotNullable() } returns this@mockk
    every { this@mockk.arguments } returns arguments.map { argument ->
        mockk<KSTypeArgument> {
            every { type } returns argument?.let { resolved -> mockk { every { resolve() } returns resolved } }
        }
    }
}

/**
 * Builds and returns a mock [KSPropertyDeclaration], which is [type] when seen as a member of any type.
 *
 * @param parent The class that declares the property, whose primary constructor may declare it too.
 * @param getterAnnotations The annotations of its getter, written with `@get:`. Without them, it has no getter.
 */
fun ksProperty(
    name: String = "ignoredName",
    type: KSType = mockk(),
    hasBackingField: Boolean = true,
    annotations: List<KSAnnotation> = emptyList(),
    parent: KSDeclaration? = null,
    getterAnnotations: List<KSAnnotation>? = null,
): KSPropertyDeclaration = mockk {
    every { simpleName } returns ksName(name)
    every { this@mockk.hasBackingField } returns hasBackingField
    every { this@mockk.annotations } returns annotations.asSequence()
    every { asMemberOf(any()) } returns type
    every { parentDeclaration } returns parent
    every { getter } returns getterAnnotations?.let { getterAnnotations ->
        getter(getterAnnotations)
    }
}

private fun getter(getterAnnotations: List<KSAnnotation>): KSPropertyGetter =
    mockk<KSPropertyGetter> { every { this@mockk.annotations } returns getterAnnotations.asSequence() }

/**
 * Builds and returns a mock [KSFunctionDeclaration] named [name].
 */
fun ksFunction(name: String, annotations: List<KSAnnotation> = emptyList()): KSFunctionDeclaration = mockk {
    every { simpleName } returns ksName(name)
    every { this@mockk.annotations } returns annotations.asSequence()
}

/**
 * Builds and returns an enum entry argument, named [entryName].
 *
 * @param annotations The annotations of the entry, such as a serial name.
 */
fun ksEnumEntry(entryName: String, annotations: List<KSAnnotation> = emptyList()): KSClassDeclaration =
    ksClassDeclaration(kind = ClassKind.ENUM_ENTRY, simpleName = entryName, annotations = annotations)

/**
 * Builds and returns a constructor parameter optionally named [name].
 *
 * @param isVal Whether it declares a property, as `val` does. A plain parameter only shares the name.
 * @param annotations The annotations Kotlin put on the parameter.
 */
fun ksParameter(
    name: String?,
    hasDefault: Boolean,
    isVal: Boolean = true,
    annotations: List<KSAnnotation> = emptyList(),
): KSValueParameter = mockk {
    every { this@mockk.name } returns name?.let { ksName(it) }
    every { this@mockk.hasDefault } returns hasDefault
    every { this@mockk.isVal } returns isVal
    every { isVar } returns false
    every { this@mockk.annotations } returns annotations.asSequence()
}