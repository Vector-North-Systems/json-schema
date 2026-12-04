package com.vectornorthsystems.fixtures.unsupported

import com.vectornorthsystems.jsonschema.SchemaExclude
import com.vectornorthsystems.jsonschema.SchemaRoot
import kotlinx.datetime.*
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

// kotlinx.datetime and kotlinx.serialization.json classes that aren't supported yet, one root each. Each property is
// excluded so the module builds; remove @SchemaExclude once the type is supported. DayOfWeek and Month are in
// LibraryEnums.

// Serialized as an ISO-8601 string; described by the java.time.LocalDate it wraps.
@SchemaRoot
data class KotlinxLocalDate(@SchemaExclude val value: LocalDate)

// Serialized as an ISO-8601 string; described by the java.time.LocalTime it wraps.
@SchemaRoot
data class KotlinxLocalTime(@SchemaExclude val value: LocalTime)

// Serialized as an ISO-8601 string; described by the java.time.LocalDateTime it wraps.
@SchemaRoot
data class KotlinxLocalDateTime(@SchemaExclude val value: LocalDateTime)

// Serialized as an ISO-8601 string; described by the java.time.YearMonth it wraps.
@SchemaRoot
data class KotlinxYearMonth(@SchemaExclude val value: YearMonth)

// Fails without explicit support: it wraps a java.time.ZoneId, which is abstract.
@SchemaRoot
data class KotlinxTimeZone(@SchemaExclude val value: TimeZone)

// Fails without explicit support: it wraps a java.time.ZoneOffset (see JavaZoneOffset).
@SchemaRoot
data class KotlinxUtcOffset(@SchemaExclude val value: UtcOffset)

// Serialized as an ISO-8601 string; described by its fields: totalMonths and days.
@SchemaRoot
data class KotlinxDatePeriod(@SchemaExclude val value: DatePeriod)

// Fails without explicit support: DateTimePeriod is sealed.
@SchemaRoot
data class KotlinxDateTimePeriod(@SchemaExclude val value: DateTimePeriod)

// Fails without explicit support: JsonElement is sealed.
@SchemaRoot
data class KotlinxJsonElement(@SchemaExclude val value: JsonElement)

// Fails without explicit support: its content is a Map of JsonElement, which is sealed; the Map also fails OPENAI.
@SchemaRoot
data class KotlinxJsonObject(@SchemaExclude val value: JsonObject)

// Fails without explicit support: its content is a List of JsonElement, which is sealed.
@SchemaRoot
data class KotlinxJsonArray(@SchemaExclude val value: JsonArray)

// Fails without explicit support: JsonPrimitive is sealed.
@SchemaRoot
data class KotlinxJsonPrimitive(@SchemaExclude val value: JsonPrimitive)
