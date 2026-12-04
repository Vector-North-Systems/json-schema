package com.vectornorthsystems.fixtures.unsupported

import com.vectornorthsystems.jsonschema.SchemaExclude
import com.vectornorthsystems.jsonschema.SchemaRoot
import java.time.LocalDate

@SchemaRoot
data class DateClasses(
    // Usually read as ISO format; without explicit support, would be described by its fields year, month, day
    @SchemaExclude
    val localDate: LocalDate
)