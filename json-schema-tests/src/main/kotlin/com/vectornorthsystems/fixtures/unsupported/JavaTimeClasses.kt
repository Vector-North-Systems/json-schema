package com.vectornorthsystems.fixtures.unsupported

import com.vectornorthsystems.jsonschema.SchemaExclude
import com.vectornorthsystems.jsonschema.SchemaRoot
import java.time.*

// java.time classes that aren't supported yet, one root each. Each property is excluded so the module builds; remove
// @SchemaExclude once the type is supported. LocalDate is in DateClasses; DayOfWeek and Month are in LibraryEnums.
// Decoders usually read these as ISO-8601 strings, while their fields describe an object.

// Without explicit support would be described by its fields: seconds and nanos.
@SchemaRoot
data class JavaInstant(@SchemaExclude val value: Instant)

// Without explicit support would be described by its fields: hour, minute, second and nano.
@SchemaRoot
data class JavaLocalTime(@SchemaExclude val value: LocalTime)

// Without explicit support would be described by its fields: a date and a time object.
@SchemaRoot
data class JavaLocalDateTime(@SchemaExclude val value: LocalDateTime)

// Fails even without the library check: its ZoneOffset holds ZoneRules, whose cache is a ConcurrentMap interface.
@SchemaRoot
data class JavaOffsetDateTime(@SchemaExclude val value: OffsetDateTime)

// Fails even without the library check: it holds a ZoneId, which is abstract, and a ZoneOffset (see JavaZoneOffset).
@SchemaRoot
data class JavaZonedDateTime(@SchemaExclude val value: ZonedDateTime)

// Without explicit support would be described by its fields: seconds and nanos.
@SchemaRoot
data class JavaDuration(@SchemaExclude val value: Duration)

// Without explicit support would be described by its fields: years, months and days.
@SchemaRoot
data class JavaPeriod(@SchemaExclude val value: Period)

// Without explicit support would be described by its field: year.
@SchemaRoot
data class JavaYear(@SchemaExclude val value: Year)

// Without explicit support would be described by its fields: year and month.
@SchemaRoot
data class JavaYearMonth(@SchemaExclude val value: YearMonth)

// Without explicit support would be described by its fields: month and day.
@SchemaRoot
data class JavaMonthDay(@SchemaExclude val value: MonthDay)

// Fails even without the library check: it holds ZoneRules, whose cache is a ConcurrentMap interface.
@SchemaRoot
data class JavaZoneOffset(@SchemaExclude val value: ZoneOffset)

// Fails even without the library check: ZoneId is abstract.
@SchemaRoot
data class JavaZoneId(@SchemaExclude val value: ZoneId)
