package com.vectornorthsystems.fixtures.unsupported

import com.vectornorthsystems.jsonschema.SchemaExclude
import com.vectornorthsystems.jsonschema.SchemaRoot
import java.util.*
import kotlin.uuid.Uuid

@SchemaRoot
data class Uuids(
    // Usually read as a string. Without explicit support would be described by: mostSignificantBits, leastSignificantBits, javaUid, mostSigBits, leastSigBits
    @SchemaExclude
    val uuid: Uuid,

    // Usually read as a string. Without explicit support would be described by: mostSigBits, leastSigBits
    @SchemaExclude
    val javaUid: UUID
)