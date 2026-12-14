package com.vectornorthsystems.fixtures.serialization

import com.vectornorthsystems.jsonschema.SchemaRoot

@SchemaRoot
data class Account(
    val userId: String,
    val status: Status,
    val cache: String = "",
)

enum class Status {
    OPEN, CLOSED
}
