package com.vectornorthsystems.jsonschema.processor.visitor.classifier

import com.google.devtools.ksp.symbol.KSTypeArgument
import com.vectornorthsystems.jsonschema.processor.doubles.ksDeclaration
import com.vectornorthsystems.jsonschema.processor.doubles.ksType
import com.vectornorthsystems.jsonschema.processor.doubles.ksTypeAlias
import com.vectornorthsystems.jsonschema.processor.doubles.ksTypeParameter
import com.vectornorthsystems.jsonschema.processor.visitor.TypeShape
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.slot
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertFailsWith

class TypeAliasHandlerTest {

    /**
     * The qualified names of the types the [arguments] resolve to, `null` for star projections.
     */
    private fun namesOf(arguments: List<KSTypeArgument>): List<String?> =
        arguments.map { it.type?.resolve()?.declaration?.qualifiedName?.asString() }

    @Test
    fun `a non-generic alias is described by the type it stands for`() {
        // Given an alias of a string:
        val target = ksType("kotlin.String")
        val type = ksType(ksTypeAlias("com.example.Name", target))

        // When processing...
        val result = TypeAliasHandler.process(type)

        // We expect the alias to hold its target, untouched.
        result shouldBe TypeShape.Alias(target)
        verify(exactly = 0) { target.replace(any()) }
    }

    @Test
    fun `a generic alias passes its type arguments to the type it stands for`() {
        // Given ArrayList<String>, where ArrayList<E> is an alias of java.util.ArrayList<E>:
        val parameter = ksTypeParameter("E")
        val target = ksType("java.util.ArrayList", ksType(parameter))
        val substituted = ksType("java.util.ArrayList", ksType("kotlin.String"))
        val type = ksType(ksTypeAlias("kotlin.collections.ArrayList", target, listOf(parameter)), ksType("kotlin.String"))
        val replaced = slot<List<KSTypeArgument>>()
        every { target.replace(capture(replaced)) } returns substituted

        // When processing...
        val result = TypeAliasHandler.process(type)

        // We expect the alias to hold its target with String in place of E.
        result shouldBe TypeShape.Alias(substituted)
        namesOf(replaced.captured) shouldBe listOf("kotlin.String")
    }

    @Test
    fun `type parameters are matched by name, not position`() {
        // Given Swapped<K, V> = Map<V, K>, used as Swapped<String, Int>:
        val k = ksTypeParameter("K")
        val v = ksTypeParameter("V")
        val target = ksType("kotlin.collections.Map", ksType(v), ksType(k))
        val alias = ksTypeAlias("com.example.Swapped", target, listOf(k, v))
        val type = ksType(alias, ksType("kotlin.String"), ksType("kotlin.Int"))
        val replaced = slot<List<KSTypeArgument>>()
        every { target.replace(capture(replaced)) } returns target

        // When processing...
        TypeAliasHandler.process(type)

        // We expect V to become Int and K to become String: Map<Int, String>.
        namesOf(replaced.captured) shouldBe listOf("kotlin.Int", "kotlin.String")
    }

    @Test
    fun `arguments that are not the alias type parameters are kept`() {
        // Given Lookup<V> = Map<String, List<V>>, used as Lookup<Int>:
        val v = ksTypeParameter("V")
        val nested = ksType("kotlin.collections.List", ksType(v))
        val target = ksType("kotlin.collections.Map", ksType("kotlin.String"), nested)
        val type = ksType(ksTypeAlias("com.example.Lookup", target, listOf(v)), ksType("kotlin.Int"))
        val replaced = slot<List<KSTypeArgument>>()
        every { target.replace(capture(replaced)) } returns target

        // When processing...
        TypeAliasHandler.process(type)

        // We expect both arguments kept, since V is only used inside List (not replaced).
        namesOf(replaced.captured) shouldBe listOf("kotlin.String", "kotlin.collections.List")
    }

    @Test
    fun `type parameters that don't belong to the alias are kept`() {
        // Given an alias with parameter E whose target uses another type parameter T:
        val e = ksTypeParameter("E")
        val t = ksTypeParameter("T")
        val target = ksType("com.example.Box", ksType(t))
        val type = ksType(ksTypeAlias("com.example.Alias", target, listOf(e)), ksType("kotlin.String"))
        val replaced = slot<List<KSTypeArgument>>()
        every { target.replace(capture(replaced)) } returns target

        // When processing...
        TypeAliasHandler.process(type)

        // We expect T to be kept, untouched.
        replaced.captured.single().type?.resolve()?.declaration shouldBe t
    }

    @Test
    fun `star projections in the target are kept`() {
        // Given an alias with parameter E whose target has a star projection:
        val e = ksTypeParameter("E")
        val target = ksType("com.example.Box", null)
        val type = ksType(ksTypeAlias("com.example.Alias", target, listOf(e)), ksType("kotlin.String"))
        val replaced = slot<List<KSTypeArgument>>()
        every { target.replace(capture(replaced)) } returns target

        // When processing...
        TypeAliasHandler.process(type)

        // We expect the star projection to be kept.
        namesOf(replaced.captured) shouldBe listOf(null)
    }

    @Test
    fun `a type that is not declared by an alias throws`() {
        // Given a type whose declaration isn't a type alias:
        val type = ksType(ksDeclaration("com.example.Thing"))

        // When processing, we expect an exception, since the chain should never route it here.
        assertFailsWith<ClassCastException> {
            TypeAliasHandler.process(type)
        }
    }
}
