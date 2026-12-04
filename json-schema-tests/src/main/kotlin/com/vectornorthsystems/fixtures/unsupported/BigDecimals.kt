package com.vectornorthsystems.fixtures.unsupported

import com.vectornorthsystems.jsonschema.SchemaExclude
import com.vectornorthsystems.jsonschema.SchemaRoot
import java.math.BigDecimal

@SchemaRoot
data class BigDecimals(
    // Usually read as a decimal; without explicit support, would be described by its fields: intVal, scale, precision
    // and stringCache
    @SchemaExclude
    val data: BigDecimal
)