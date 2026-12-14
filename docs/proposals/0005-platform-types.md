# 0005: Platform types

**Status:** Accepted; step 1 implemented in 0.5.0

## Motivation
The type classifier ends with `else -> TypeShape.Object(declaration)`, so any class it doesn't know is described by
its backing fields. For types with their own serializer, that isn't what the decoder reads:

| Type | Natural schema | kotlinx.serialization reads |
|---|---|---|
| `kotlin.time.Duration` | `integer` (a value class of `Long`) | An ISO-8601 string |
| `kotlin.time.Instant` | An object with its fields | An ISO-8601 string |
| `kotlin.uuid.Uuid` | An object with two integers | A string |
| `kotlinx.datetime.LocalDate` and the others | An object with their fields | A string |
| `java.time.*`, `java.util.UUID`, `BigDecimal` | An object with their fields, or a failure | Depends on the serializer |

The model follows the schema, so the response is valid against it and still fails to decode. Types like these are
common in extraction schemas (dates, durations, identifiers, amounts), so the library should describe them as their
decoders read them, and refuse the ones it can't.

## Proposal
Three steps, each releasable on its own.

### 1. Fail closed (0.5.0)
A class in `kotlin.`, `kotlinx.`, `java.` or `javax.` that isn't mapped becomes `TypeShape.Unsupported`, with an error
that names the type. The [Errors](../reference/errors.md#types) reference gives the workaround: a `String` property or
`@SchemaExclude`.

- `Pair`, `Triple` and `Unit` stay objects, which matches their serializers: `Unit` is written as `{}`.
- Enum classes keep their current handling, so `java.time.DayOfWeek` and `kotlinx.datetime.Month` still become string
  enums of their entry names, as their serializers write them. The enum check must come before the package check.
- Library value classes, like `Duration`, are no longer unwrapped: unwrapping assumes the default encoding, the
  underlying value, which their serializers replace. The package check must come before the value class check.
- Concrete collections and maps, like `ArrayList`, `LinkedList`, `HashMap` or `TreeMap`, are listed with the known
  collection and map types, so they produce an array or an object like their interfaces.

This breaks the build of modules that use one of these types today, so it goes in the changelog under Changed, with
the workaround.

### 2. Map the Kotlin types
These have serializers in kotlinx.serialization or kotlinx-datetime, all encoding as ISO strings, so the schema can
match them without any input from the user. They also exist in common code, so they work in Multiplatform.

| Type | Schema |
|---|---|
| `kotlin.time.Instant` | `{"type": "string", "format": "date-time"}` |
| `kotlin.time.Duration` | `{"type": "string", "format": "duration"}` |
| `kotlin.uuid.Uuid` | `{"type": "string", "format": "uuid"}` |
| `kotlinx.datetime.LocalDate` | `{"type": "string", "format": "date"}` |
| `kotlinx.datetime.LocalTime` | `{"type": "string"}`, see below |
| `kotlinx.datetime.LocalDateTime` | `{"type": "string"}`, see below |
| `kotlinx.datetime.YearMonth` | `{"type": "string"}`, e.g. `2026-11`: JSON Schema has no year-month format |

**Local times get no format.** JSON Schema's `date-time` and `time` formats follow RFC 3339, which requires a UTC
offset. `LocalTime` and `LocalDateTime` have none, so a model told to write a `date-time` may write
`2026-11-23T22:40:00Z`, which `LocalDateTime` can't decode. They get a plain string, with a generated description
that names the expected shape, like "A local date and time, ISO-8601, without an offset, e.g. 2026-11-23T22:40:00".
`LocalDate` maps cleanly, since RFC 3339's `full-date` has no offset.

Other kotlinx-datetime types, like `UtcOffset`, `TimeZone` or `DatePeriod`, stay unsupported until there's a need.

### 3. Map the Java types, on the JVM
These have no serializers in kotlinx.serialization; users write their own, attached with `@Serializable(with = ...)`
or `@Contextual`, and the processor can't see how those encode. The mapping has to be a convention, with an escape
hatch:

| Type | Schema | Basis |
|---|---|---|
| `java.time.Instant`, `OffsetDateTime` | `{"type": "string", "format": "date-time"}` | Convention: ISO-8601 |
| `java.time.LocalDate` | `{"type": "string", "format": "date"}` | Convention: ISO-8601 |
| `java.time.LocalTime`, `LocalDateTime` | `{"type": "string"}`, as in step 2 | Convention: ISO-8601 |
| `java.time.Duration` | `{"type": "string", "format": "duration"}` | Convention: ISO-8601 |
| `java.util.UUID` | `{"type": "string", "format": "uuid"}` | Convention |
| `java.math.BigDecimal`, `BigInteger` | Build error without `@SchemaType` | No convention: both strings and numbers are common |

- **Dates, times and UUIDs** default to ISO strings, which nearly every serializer for them writes.
- **`ZonedDateTime`** stays unsupported: its ISO form adds a zone ID, like `2026-11-23T22:40+01:00[Europe/Amsterdam]`,
  which isn't RFC 3339.
- **`BigDecimal` and `BigInteger`** need the user to say how their serializer encodes them.

The escape hatch is a property annotation that overrides the mapped type, and combines with `@SchemaFormat`:

```kotlin
@Serializable(with = BigDecimalAsStringSerializer::class)
@SchemaType(JsonType.STRING)
val price: BigDecimal

@Serializable(with = InstantAsEpochSecondsSerializer::class)
@SchemaType(JsonType.INTEGER)
val createdAt: Instant
```

Boxed primitives and `java.util` interfaces need no mapping: Kotlin maps `java.lang.Integer` to `Int` and
`java.util.List` to `List` in Kotlin signatures. The common concrete collections and maps are covered since step 1.

### Build errors
- An unmapped class from a platform package (step 1).
- `BigDecimal` or `BigInteger` without `@SchemaType` (step 3).
- `@SchemaType` with a `JsonType` that doesn't fit the constraints on the property, e.g. `@SchemaMinimum` with
  `JsonType.STRING`.

## Decoding
The point of the proposal: every mapped type is described the way its serializer writes it. Built-in serializers
(step 2) are matched exactly. Conventions (step 3) are matched by documentation, and `@SchemaType` covers the rest; a
mismatch there fails at decoding, as it would with any custom serializer, so the README should say so next to the
table.

## Provider support
- **OpenAI** supports `date-time`, `time`, `date`, `duration` and `uuid`, so every format above passes through.
- **Gemini:** to verify which formats it accepts. An unsupported format can be dropped and moved into the description
  by a lowering step, which is safe: the format only guides the model, and the decoder doesn't depend on it.
- **Anthropic:** to verify when its dialect is added.

## Implementation notes
- Steps 2 and 3 are one table-driven rule in the classifier, matched by qualified name, so new types are new rows.
- Java types are matched by name too, so the rule works without them on the classpath, and never fires in common
  code, where they don't exist.
- The generated descriptions for local times are added only when the property has no `@SchemaDescription`, or
  appended to it.
- Docs: a row per type in the Types reference, and each error in the Errors reference.

## Alternatives considered
- **Reading the serializer.** The processor sees `@Serializable(with = ...)`, but not what the serializer's code
  writes, since KSP can't run code. A naming convention (`...AsStringSerializer`) would be guesswork.
- **`date-time` for local times.** Matches what the types look like, but invites offsets they can't decode.
- **A `pattern` for local times,** e.g. `^\d{2}:\d{2}(:\d{2}(\.\d+)?)?$`. Stricter than a description, but providers
  support different regex subsets, and `pattern` isn't in the library yet. Worth revisiting with `@SchemaPattern`.
- **A convention for `BigDecimal`,** e.g. always a string. Simpler, but wrong for every serializer that writes a
  number, and the failure only shows at decoding.
- **A subtype check on `Collection` and `Map`** for concrete collections, instead of listing them. It would also cover
  `WeakHashMap`, `Vector` or a user's own subclass, but it has to find the element type through the supertypes, since
  `class Tags : ArrayList<String>()` has no type arguments of its own. Listing the common ones was enough for step 1.

## Open questions
- **Name:** `@SchemaType(JsonType.STRING)` or something narrower, like `@SchemaAsString`? A general override also
  covers serializers that write numbers or objects.
- **More packages to fail closed:** `android.` and `androidx.` have the same problem, e.g. `android.net.Uri`.
- **kotlinx-datetime's `Instant`** was replaced by `kotlin.time.Instant` in kotlinx-datetime 0.7, and now only exists
  in its separate compat artifact (e.g. `0.8.0-0.6.x-compat`). Map it too, for projects that still use that artifact?
- **User value classes with their own serializer,** e.g. `@Serializable(with = ...)` on a value class, are still
  unwrapped, which has the same problem as `Duration` had. Fail them too, or trust the default encoding?
- **Custom serializers on properties and classes,** like `@Serializable(with = ...)`, `@Contextual`, Gson's
  `@JsonAdapter` or Jackson's `@JsonSerialize`, are ignored today: the schema describes the type as usual. Once
  `@SchemaType` exists, should a custom serializer without it fail the build, or warn? Enums are handled separately,
  through the [serialization libraries](../reference/serialization.md#enums), since they can't take `@SchemaType`.
