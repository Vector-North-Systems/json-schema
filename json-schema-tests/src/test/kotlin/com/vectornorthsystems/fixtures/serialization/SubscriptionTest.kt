package com.vectornorthsystems.fixtures.serialization

import com.vectornorthsystems.assertSchemas
import com.vectornorthsystems.fixtures.serialization.gson.SubscriptionGsonSchema
import com.vectornorthsystems.fixtures.serialization.jackson.SubscriptionJacksonSchema
import com.vectornorthsystems.fixtures.serialization.kotlinx.SubscriptionKotlinxSerializationSchema
import com.vectornorthsystems.fixtures.serialization.moshi.SubscriptionMoshiSchema
import com.vectornorthsystems.fixtures.serialization.precedence.SubscriptionPrecedenceSchema
import kotlin.test.Test

/**
 * The serialization libraries' annotations: the same subscription, annotated with each library.
 */
class SubscriptionTest {

    @Test
    fun `a subscription without serialization annotations`() {
        // Kotlin names, and only the properties without a default are required.
        assertSchemas(name = "Subscription", schemaOf = SubscriptionSchema::getOrNull)
    }

    @Test
    fun `a subscription with kotlinx serialization annotations`() {
        // `@SerialName` renames a property and the entries, `@Required` requires `plan`, `@Transient` leaves out `cache`.
        assertSchemas(
            name = "SubscriptionKotlinxSerialization",
            schemaOf = SubscriptionKotlinxSerializationSchema::getOrNull
        )
    }

    @Test
    fun `a subscription with moshi annotations`() {
        // `@Json(name)` renames a property and the entries, `@Json(ignore = true)` leaves out `cache`.
        assertSchemas(name = "SubscriptionMoshi", schemaOf = SubscriptionMoshiSchema::getOrNull)
    }

    @Test
    fun `a subscription with gson annotations`() {
        // `@SerializedName` renames a property, ignoring its `alternate` names, and the entries. `cache` is
        // `@kotlin.jvm.Transient`, which isn't read.
        assertSchemas(name = "SubscriptionGson", schemaOf = SubscriptionGsonSchema::getOrNull)
    }

    @Test
    fun `a subscription with jackson annotations`() {
        // `@JsonProperty` renames a property and the entries and requires `plan`, `@JsonIgnore` leaves out `cache`.
        assertSchemas(name = "SubscriptionJackson", schemaOf = SubscriptionJacksonSchema::getOrNull)
    }

    @Test
    fun `annotations of several libraries combine`() {
        // Agreeing names, left out over required, and required kept across a rename.
        assertSchemas(name = "SubscriptionPrecedence", schemaOf = SubscriptionPrecedenceSchema::getOrNull)
    }
}
