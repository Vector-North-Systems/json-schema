package com.vectornorthsystems.fixtures.unsupported

import com.vectornorthsystems.assertSchemas
import com.vectornorthsystems.jsonschema.SchemaTarget
import kotlin.test.Test

/**
 * Library types that aren't supported yet. Their properties are excluded with `@SchemaExclude`, so their schemas only
 * change when a fixture does: supporting a type means removing the annotation and updating its expected schemas.
 */
class UnsupportedSchemaTest {

    @Test
    fun `kotlin classes`() {
        // Each schema is an empty object, its only property excluded.
        assertAll(
            "KotlinIntRange" to KotlinIntRangeSchema::getOrNull,
            "KotlinLongRange" to KotlinLongRangeSchema::getOrNull,
            "KotlinCharRange" to KotlinCharRangeSchema::getOrNull,
            "KotlinRegex" to KotlinRegexSchema::getOrNull,
            "KotlinResult" to KotlinResultSchema::getOrNull,
        )
    }

    @Test
    fun `kotlin time and uuid classes`() {
        // Only `name` remains in TimeClasses, and Uuids is an empty object.
        assertAll(
            "TimeClasses" to TimeClassesSchema::getOrNull,
            "Uuids" to UuidsSchema::getOrNull,
        )
    }

    @Test
    fun `java time classes`() {
        // Each schema is an empty object, its only property excluded.
        assertAll(
            "DateClasses" to DateClassesSchema::getOrNull,
            "JavaInstant" to JavaInstantSchema::getOrNull,
            "JavaLocalTime" to JavaLocalTimeSchema::getOrNull,
            "JavaLocalDateTime" to JavaLocalDateTimeSchema::getOrNull,
            "JavaOffsetDateTime" to JavaOffsetDateTimeSchema::getOrNull,
            "JavaZonedDateTime" to JavaZonedDateTimeSchema::getOrNull,
            "JavaDuration" to JavaDurationSchema::getOrNull,
            "JavaPeriod" to JavaPeriodSchema::getOrNull,
            "JavaYear" to JavaYearSchema::getOrNull,
            "JavaYearMonth" to JavaYearMonthSchema::getOrNull,
            "JavaMonthDay" to JavaMonthDaySchema::getOrNull,
            "JavaZoneOffset" to JavaZoneOffsetSchema::getOrNull,
            "JavaZoneId" to JavaZoneIdSchema::getOrNull,
        )
    }

    @Test
    fun `other java classes`() {
        // Each schema is an empty object, its only property excluded.
        assertAll(
            "BigDecimals" to BigDecimalsSchema::getOrNull,
            "JavaBigInteger" to JavaBigIntegerSchema::getOrNull,
            "JavaLocale" to JavaLocaleSchema::getOrNull,
            "JavaCurrency" to JavaCurrencySchema::getOrNull,
            "JavaDate" to JavaDateSchema::getOrNull,
            "JavaOptional" to JavaOptionalSchema::getOrNull,
            "JavaBitSet" to JavaBitSetSchema::getOrNull,
            "JavaUri" to JavaUriSchema::getOrNull,
            "JavaUrl" to JavaUrlSchema::getOrNull,
            "JavaFile" to JavaFileSchema::getOrNull,
            "JavaPath" to JavaPathSchema::getOrNull,
            "JavaCharset" to JavaCharsetSchema::getOrNull,
            "JavaPattern" to JavaPatternSchema::getOrNull,
            "JavaAtomicInteger" to JavaAtomicIntegerSchema::getOrNull,
        )
    }

    @Test
    fun `kotlinx classes`() {
        // Each schema is an empty object, its only property excluded.
        assertAll(
            "KotlinxLocalDate" to KotlinxLocalDateSchema::getOrNull,
            "KotlinxLocalTime" to KotlinxLocalTimeSchema::getOrNull,
            "KotlinxLocalDateTime" to KotlinxLocalDateTimeSchema::getOrNull,
            "KotlinxYearMonth" to KotlinxYearMonthSchema::getOrNull,
            "KotlinxTimeZone" to KotlinxTimeZoneSchema::getOrNull,
            "KotlinxUtcOffset" to KotlinxUtcOffsetSchema::getOrNull,
            "KotlinxDatePeriod" to KotlinxDatePeriodSchema::getOrNull,
            "KotlinxDateTimePeriod" to KotlinxDateTimePeriodSchema::getOrNull,
            "KotlinxJsonElement" to KotlinxJsonElementSchema::getOrNull,
            "KotlinxJsonObject" to KotlinxJsonObjectSchema::getOrNull,
            "KotlinxJsonArray" to KotlinxJsonArraySchema::getOrNull,
            "KotlinxJsonPrimitive" to KotlinxJsonPrimitiveSchema::getOrNull,
        )
    }

    private fun assertAll(vararg fixtures: Pair<String, (SchemaTarget) -> String?>) {
        fixtures.forEach { (name, schemaOf) -> assertSchemas(name = name, schemaOf = schemaOf) }
    }
}
