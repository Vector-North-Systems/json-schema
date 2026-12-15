package com.vectornorthsystems.fixtures.serialization

import com.vectornorthsystems.jsonschema.SchemaRoot

/**
 * A subscription with no serialization annotations: every property and entry keeps its Kotlin name.
 *
 * Each library's package has the same class with its annotations.
 */
@SchemaRoot
data class Subscription(
    val subscriptionId: String,
    val status: Status,
    val plan: String = "free",
    val cache: String = "",
)

enum class Status {
    ACTIVE, CANCELED
}
