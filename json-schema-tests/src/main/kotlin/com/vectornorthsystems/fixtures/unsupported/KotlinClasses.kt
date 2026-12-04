package com.vectornorthsystems.fixtures.unsupported

import com.vectornorthsystems.jsonschema.SchemaExclude
import com.vectornorthsystems.jsonschema.SchemaRoot

// Classes from the kotlin package that aren't supported yet, one root each. Each property is excluded so the module
// builds; remove @SchemaExclude once the type is supported. Pair, Triple and Unit are in LibraryClasses.

// No serializer in kotlinx.serialization; described by its fields: first, last and step.
@SchemaRoot
data class KotlinIntRange(@SchemaExclude val value: IntRange)

// No serializer in kotlinx.serialization; described by its fields: first, last and step.
@SchemaRoot
data class KotlinLongRange(@SchemaExclude val value: LongRange)

// No serializer in kotlinx.serialization; described by its fields: first, last and step.
@SchemaRoot
data class KotlinCharRange(@SchemaExclude val value: CharRange)

// Fails without explicit support: it wraps a java.util.regex.Pattern (see JavaPattern).
@SchemaRoot
data class KotlinRegex(@SchemaExclude val value: Regex)

// Fails without explicit support: it's a value class wrapping an Any?.
@SchemaRoot
data class KotlinResult(@SchemaExclude val value: Result<String>)
