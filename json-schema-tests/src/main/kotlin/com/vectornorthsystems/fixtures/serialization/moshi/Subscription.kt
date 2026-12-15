package com.vectornorthsystems.fixtures.serialization.moshi

import com.squareup.moshi.Json
import com.vectornorthsystems.jsonschema.SchemaRoot

/**
 * [com.vectornorthsystems.fixtures.serialization.Subscription] with Moshi: `@Json(name)` renames and
 * `@Json(ignore = true)` leaves out. Moshi can't require a property, so `plan` stays optional.
 *
 * `@Json` goes on the constructor parameter.
 */
@SchemaRoot(name = "SubscriptionMoshiSchema")
data class Subscription(
    @Json(name = "id")
    val subscriptionId: String,
    val status: Status,
    val plan: String = "free",
    @Json(ignore = true)
    val cache: String = "",
)

enum class Status {
    @Json(name = "active")
    ACTIVE,

    @Json(name = "closed")
    CANCELED
}
