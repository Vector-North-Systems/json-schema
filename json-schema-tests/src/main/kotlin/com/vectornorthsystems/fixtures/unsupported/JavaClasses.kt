package com.vectornorthsystems.fixtures.unsupported

import com.vectornorthsystems.jsonschema.SchemaExclude
import com.vectornorthsystems.jsonschema.SchemaRoot
import java.io.File
import java.math.BigInteger
import java.net.URI
import java.net.URL
import java.nio.charset.Charset
import java.nio.file.Path
import java.util.*
import java.util.concurrent.atomic.AtomicInteger
import java.util.regex.Pattern

// Other java classes that aren't supported yet, one root each. Each property is excluded so the module builds; remove
// @SchemaExclude once the type is supported. BigDecimal is in BigDecimals.kt, UUID in UuidClass.kt and TimeUnit in
// LibraryEnums.

// Usually read as a number or a string; without explicit support, would be described by its fields: signum, mag and caches.
@SchemaRoot
data class JavaBigInteger(@SchemaExclude val value: BigInteger)

// Fails without explicit support: its extensions are a Map with Char keys, which also fails OPENAI.
@SchemaRoot
data class JavaLocale(@SchemaExclude val value: Locale)

// Usually read as its currency code; without explicit support, would be described by its fields: currencyCode, defaultFractionDigits and numericCode.
@SchemaRoot
data class JavaCurrency(@SchemaExclude val value: Currency)

// Fails without explicit support: it holds a sun.util.calendar BaseCalendar.Date, an abstract class.
@SchemaRoot
data class JavaDate(@SchemaExclude val value: Date)

// Usually read as the value or null; without explicit support, would be described by its field: value.
@SchemaRoot
data class JavaOptional(@SchemaExclude val value: Optional<String>)

// No common form; without explicit support, would be described by its fields: words, wordsInUse and sizeIsSticky.
@SchemaRoot
data class JavaBitSet(@SchemaExclude val value: BitSet)

// Usually read as a string; without explicit support, would be described by its fields: scheme, host, path and others.
@SchemaRoot
data class JavaUri(@SchemaExclude val value: URI)

// Fails without explicit support: it holds an InetAddress and a URLStreamHandler, both abstract.
@SchemaRoot
data class JavaUrl(@SchemaExclude val value: URL)

// Fails without explicit support: it holds a Path, an interface.
@SchemaRoot
data class JavaFile(@SchemaExclude val value: File)

// Fails without explicit support: Path is an interface.
@SchemaRoot
data class JavaPath(@SchemaExclude val value: Path)

// Fails without explicit support: Charset is abstract.
@SchemaRoot
data class JavaCharset(@SchemaExclude val value: Charset)

// Fails without explicit support: it holds CharPredicate interfaces and a Map, which also fails OPENAI.
@SchemaRoot
data class JavaPattern(@SchemaExclude val value: Pattern)

// Usually read as a number; without explicit support, would be described by its field: value.
@SchemaRoot
data class JavaAtomicInteger(@SchemaExclude val value: AtomicInteger)
