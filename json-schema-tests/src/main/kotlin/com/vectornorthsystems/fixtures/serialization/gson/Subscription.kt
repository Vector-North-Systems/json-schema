package com.vectornorthsystems.fixtures.serialization.gson

import com.google.gson.annotations.SerializedName
import com.vectornorthsystems.jsonschema.SchemaRoot

/**
 * [com.vectornorthsystems.fixtures.serialization.Subscription] with Gson: `@SerializedName` renames, and its
 * `alternate` names, only accepted when reading, are ignored. Gson can't require a property, so `plan` stays optional.
 *
 * Gson skips `cache` since it's `@kotlin.jvm.Transient`, but kotlinx.serialization doesn't, and the processor can't
 * tell which one decodes the class: it's included.
 *
 * `@SerializedName` goes on the backing field.
 */
@SchemaRoot(name = "SubscriptionGsonSchema")
data class Subscription(
    @SerializedName("id", alternate = ["subscription_id"])
    val subscriptionId: String,
    val status: Status,
    val plan: String = "free",
    @Transient
    val cache: String = "",
)

enum class Status {
    @SerializedName("active")
    ACTIVE,

    @SerializedName("closed")
    CANCELED
}
