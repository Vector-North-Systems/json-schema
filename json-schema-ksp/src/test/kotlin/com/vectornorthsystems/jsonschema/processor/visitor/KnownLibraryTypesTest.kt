package com.vectornorthsystems.jsonschema.processor.visitor

import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KnownLibraryTypesTest {

    @Test
    fun `classes in the library packages match`() {
        // Given classes from the kotlin, kotlinx, java and javax packages...
        listOf(
            "kotlin.time.Duration",
            "kotlinx.datetime.LocalDate",
            "java.math.BigDecimal",
            "javax.money.MonetaryAmount",
        ).forEach { qualifiedName ->
            // We expect each to match:
            assertTrue(KnownLibraryTypes.matchesAny(qualifiedName), "$qualifiedName should match")
        }
    }

    @Test
    fun `classes in other packages don't match`() {
        // Given classes outside the library packages, including names that only start like them...
        listOf(
            "com.example.Book",
            "kotlinish.Thing",
            "javascript.Thing",
        ).forEach { qualifiedName ->
            // We expect none to match:
            assertFalse(KnownLibraryTypes.matchesAny(qualifiedName), "$qualifiedName shouldn't match")
        }
    }

    @Test
    fun `library classes described by their fields don't match`() {
        // Given Pair, Triple and Unit, whose fields match how they're serialized...
        listOf("kotlin.Pair", "kotlin.Triple", "kotlin.Unit").forEach { qualifiedName ->
            // We expect none to match:
            assertFalse(KnownLibraryTypes.matchesAny(qualifiedName), "$qualifiedName shouldn't match")
        }
    }

    @Test
    fun `a missing name doesn't match`() {
        // Given a class without a qualified name, such as a local or anonymous class...
        // We expect it not to match:
        assertFalse(KnownLibraryTypes.matchesAny(null))
    }
}
