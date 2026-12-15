package com.vectornorthsystems.fixtures.serialization.jackson

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.vectornorthsystems.jsonschema.SchemaRoot

/**
 * [com.vectornorthsystems.fixtures.serialization.Subscription] with Jackson: `@JsonProperty(value)` renames,
 * `@JsonProperty(required = true)` requires, keeping the Kotlin name, and `@JsonIgnore` leaves out.
 *
 * `@JsonProperty` goes on the constructor parameter, and `@JsonIgnore` on the backing field.
 */
@SchemaRoot(name = "SubscriptionJacksonSchema")
data class Subscription(
    @JsonProperty("id")
    val subscriptionId: String,
    val status: Status,
    @JsonProperty(required = true)
    val plan: String = "free",
    @JsonIgnore
    val cache: String = "",
)

enum class Status {
    @JsonProperty("active")
    ACTIVE,

    @JsonProperty("closed")
    CANCELED
}
