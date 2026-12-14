# Types

[Kotlin's basic types](https://kotlinlang.org/docs/types-overview.html#basic-types) and the most common collection
types are supported and produce a JSON Schema type, as listed below. This page also covers the types that fail the
build, which properties are included and required, and how generic and recursive classes are described.

These rules apply to all dialects, except where [a dialect rejects a type](#types-a-dialect-rejects).

## Types
| Kotlin                                                            | JSON Schema                                   |
|-------------------------------------------------------------------|-----------------------------------------------|
| `Int`, `Long`, `Short`, `Byte`                                    | `integer`                                     |
| `UInt`, `ULong`, `UShort`, `UByte`                                | `integer` with `minimum` 0                    |
| `Float`, `Double`                                                 | `number`                                      |
| `Boolean`                                                         | `boolean`                                     |
| `String`, `Char`                                                  | `string`                                      |
| Enum classes                                                      | `string` with `enum` set to the entry names, or their [serial names](serialization.md#enums) |
| `Array`, `List`, `Set`, `Collection`, `Iterable` (mutable or not) | `array`, with `items` from the element type   |
| `IntArray`, `BooleanArray` and the other primitive arrays         | `array` of the matching primitive             |
| `Map<String, V>` and `MutableMap<String, V>`                      | `object` with `additionalProperties` from `V` |
| Value classes                                                     | The type they wrap                            |
| Type aliases                                                      | The type they stand for                       |
| Other classes and objects                                         | `object` with their `properties`              |

The following conversion rules also apply.

### Nullable types
Nullable types allow `null`. For example:
```kotlin
// A nullable property
val bio: String?
```
This produces:
```json
"bio": {"type": ["string", "null"]}
```

A nullable enum also lists `null` among its `enum` values. Because `enum` restricts the value independently of `type`,
a `null` value would otherwise fail validation. Consider:
```kotlin
// A Kotlin enum
enum class UnitSystem {
    METRIC,
    IMPERIAL
}

// A nullable property of the above enum type
val unitSystem: UnitSystem? = null
```
This produces:
```json
"unitSystem": {"type": ["string", "null"], "enum": ["METRIC", "IMPERIAL", null]}
```

### Value classes
Value classes are described by the type they wrap. This follows kotlinx.serialization, which encodes them as the bare
value:

```kotlin
// A Kotlin value class
@JvmInline
value class UserId(val value: String)

// A property of the value class above
val id: UserId
```
This produces:
```json
"id": {"type": "string"}
```

### Type aliases
Type aliases are resolved to the type they stand for, keeping their nullability.

### Map keys
Map keys must be `String`; any other key type fails the build. See [Errors](errors.md#types).

## Library types
Some classes from the Kotlin and Java libraries are supported naturally, so to speak: they follow the rules above, and
the schema they produce matches how they're serialized.

| Kotlin                                                                                                    | JSON Schema                                         |
|-----------------------------------------------------------------------------------------------------------|-----------------------------------------------------|
| `ArrayList`, `HashSet`, `LinkedHashSet`, `ArrayDeque`, and `java.util`'s `LinkedList`, `TreeSet` and `ArrayDeque` | `array`, like `List` and `Set`                |
| `HashMap<String, V>`, `LinkedHashMap<String, V>`, and `java.util`'s `TreeMap` and `ConcurrentHashMap`     | `object` with `additionalProperties`, like `Map`    |
| `Pair`, `Triple`                                                                                          | `object` with `first`, `second` and `third`         |
| `Unit`                                                                                                    | An empty `object`                                   |
| Library enums, such as `java.time.DayOfWeek`, `java.time.Month`, `TimeUnit` and `DurationUnit`            | `string` with `enum` set to the entry names         |

Other library types fail the build until they're supported directly; see
[Types that aren't supported](#types-that-arent-supported) and item 3 of the [roadmap](../roadmap.md).

## Types a dialect rejects
Some dialects reject types that others accept:

| Type or property | `GEMINI`  | `OPENAI`                                                              |
|------------------|-----------|-----------------------------------------------------------------------|
| `Map<String, V>` | Supported | Build error. See [Replacing a map](../guides/openai.md#replacing-a-map) |
| A required, nullable property whose type is the class that declares it, e.g. `val parent: Category?` in `Category` | Build error. See [Recursive properties](../guides/gemini.md#recursive-properties) | Supported |

## Types that aren't supported

Custom classes are decomposed by their fields and assembled in the schema as the collective schema of those fields.
This is generally not the desired schema output for known library classes, such as those where the backing fields
don't match the most common serial representation.

Some notable examples are:

| Type                                          | Schema before 0.5.0                       | kotlinx.serialization reads |
|-----------------------------------------------|-------------------------------------------|-----------------------------|
| `kotlin.time.Duration`                        | `integer` (a value class of `Long`)       | An ISO-8601 string          |
| `kotlin.time.Instant`                         | An object with its fields                 | An ISO-8601 string          |
| `kotlin.uuid.Uuid`                            | An object with two integers               | A string                    |
| `kotlinx.datetime.LocalDate` and the others   | An object with their fields               | A string                    |
| `java.time.*`, `java.util.UUID`, `BigDecimal` | An object with their fields, or a failure | Depends on the decoder      |

Before 0.5.0, these were described by their backing fields, like any other class, so `BigDecimal` became
`{"type":"object","properties":{"intVal":...`. That doesn't match what a decoder accepts, so since 0.5.0 they fail the
build until they're supported directly.

This includes `Duration`, even though it's a value class: the value-class rule would describe it as the `Long` it
wraps, but a number without a unit can't be decoded as a duration.

These fail the build in every dialect; see [Errors](errors.md#types).

- `Any`, since it could be anything.
- Interfaces, sealed classes and abstract classes, until `anyOf` is supported (see the [roadmap](../roadmap.md)).
- Library classes from the `kotlin.*`, `kotlinx.*`, `java.*` and `javax.*` packages that aren't in
  [Library types](#library-types) (see item 3 of the [roadmap](../roadmap.md)).

## Properties
- Only properties with a backing field are included. Computed and delegated properties aren't data, so they're left
  out. Inherited properties are included.
- Properties marked with `@SchemaExclude` are left out, and so are those a serialization library skips, like
  kotlinx.serialization's `@Transient`.
- Property names are the Kotlin names, or the names a serialization library gives them, like `@SerialName("user_id")`.
  See [Serialization libraries](serialization.md).
- Properties are written in declaration order today. The order isn't a documented guarantee yet; see the
  [roadmap](../roadmap.md).

### Required properties
Which properties are required depends on the dialect; see
[Required and nullable properties](../concepts.md#required-and-nullable-properties). In the dialects that have
optional properties:

- Primary constructor parameters without a default are required. They're matched to properties by name in the class
  being described, so an inherited property is required when the subclass's constructor takes it without a default.
- Properties with a default, or declared in the class body, are optional, since they always have an initial value.
- `@SchemaRequired` makes a property required, even with a default, and so do kotlinx.serialization's `@Required` and
  Jackson's `@JsonProperty(required = true)`.

For classes from compiled libraries, see the [known issues](../roadmap.md#known-issues).

## Generics
- Type parameters take the type arguments of each use, so `Box<String>` and `Box<Int>` get different schemas.
- `@SchemaRoot` classes can't have type parameters.

## Recursion and shared classes
- A root that contains itself is referenced with `"$ref": "#"`.
- A nested class that contains itself, or is used in more than one place, is defined once in `$defs` and referenced
  with `"$ref": "#/$defs/<Name>"`.
- A nullable reference becomes `"anyOf": [{"$ref": ...}, {"type": "null"}]`.
- Objects can nest at most 32 levels deep, which catches generic types that grow without repeating, e.g. a `Box<T>`
  holding a `Box<List<T>>`.

For example:

```kotlin
data class Employee(
    val name: String,
    val reports: List<Employee>,
    val manager: Employee? = null
)

@SchemaRoot
data class Organization(val head: Employee)
```

gives, in the `GEMINI` dialect:

```json
{
  "type": "object",
  "properties": {
    "head": {"$ref": "#/$defs/Employee"}
  },
  "required": ["head"],
  "$defs": {
    "Employee": {
      "type": "object",
      "properties": {
        "name": {"type": "string"},
        "reports": {
          "type": "array",
          "items": {"$ref": "#/$defs/Employee"}
        },
        "manager": {
          "anyOf": [{"$ref": "#/$defs/Employee"}, {"type": "null"}]
        }
      },
      "required": ["name", "reports"]
    }
  }
}
```

## Next
- [Annotations](annotations.md), for adding descriptions, formats and bounds, or making properties required or
  leaving them out.
- [Errors](errors.md), for every build error a type or property can produce, and how to fix it.
