package com.vectornorthsystems.fixtures.unsupported

import com.vectornorthsystems.jsonschema.SchemaExclude
import com.vectornorthsystems.jsonschema.SchemaRoot
import kotlin.time.Duration
import kotlin.time.Instant

@SchemaRoot
data class TimeClasses(
    val name: String,

    /**
     * The backing field of this value class is used here for schema generation: a Long, mapped to a schema integer.
     * However, obtaining a Duration from an int doesn't make sense without a time unit.
     */
    @SchemaExclude
    val duration: Duration,

    @SchemaExclude
    val instant: Instant
)