package com.vectornorthsystems.fixtures.serialization.precedence

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.google.gson.annotations.SerializedName
import com.squareup.moshi.Json
import com.vectornorthsystems.jsonschema.SchemaExclude
import com.vectornorthsystems.jsonschema.SchemaRequired
import com.vectornorthsystems.jsonschema.SchemaRoot
import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * How the libraries' annotations and this library's combine on the same property.
 *
 * Only the combinations that build: libraries that disagree on a name, or two properties with the same name, fail it.
 */
@Serializable
@SchemaRoot(name = "SubscriptionPrecedenceSchema")
data class Subscription(
    // Every library renames it, to the same name.
    @SerialName("id")
    @Json(name = "id")
    @SerializedName("id")
    @JsonProperty("id")
    val subscriptionId: String,

    val status: Status,

    // Left out by one library and renamed by another: left out, so its name doesn't clash with `status`.
    @JsonIgnore
    @Json(name = "status")
    val legacyStatus: String = "",

    // Left out by a library, required by this one: left out.
    @Transient
    @SchemaRequired
    val cache: String = "",

    // Left out by this library, required by another: left out.
    @SchemaExclude
    @Required
    val auditLog: String = "",

    // Without a default and required by its own library, but left out by it: left out.
    @JsonIgnore
    @JsonProperty(required = true)
    val etag: String,

    // Renamed with a default: still optional.
    @SerialName("plan_name")
    val plan: String = "free",

    // Renamed by a library, required by this one: required, under the new name.
    @SerialName("renews_at")
    @SchemaRequired
    val renewsAt: String = "",

    // Required by one library, renamed by another: required, under the new name.
    @Required
    @JsonProperty("seats")
    val seatCount: Int = 1,
)

enum class Status {
    // Renamed by two libraries, to the same name.
    @SerialName("active")
    @JsonProperty("active")
    ACTIVE,

    // Renamed by one library only.
    @Json(name = "closed")
    CANCELED
}
