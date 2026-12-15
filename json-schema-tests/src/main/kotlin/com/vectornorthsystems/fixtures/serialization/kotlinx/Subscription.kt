package com.vectornorthsystems.fixtures.serialization.kotlinx

import com.vectornorthsystems.jsonschema.SchemaRoot
import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * [com.vectornorthsystems.fixtures.serialization.Subscription] with kotlinx.serialization: `@SerialName` renames,
 * `@Required` requires and `@Transient` leaves out.
 */
@Serializable
@SchemaRoot(name = "SubscriptionKotlinxSerializationSchema")
data class Subscription(
    @SerialName("id")
    val subscriptionId: String,
    val status: Status,
    @Required
    val plan: String = "free",
    @Transient
    val cache: String = "",
)

enum class Status {
    @SerialName("active")
    ACTIVE,

    @SerialName("closed")
    CANCELED
}
