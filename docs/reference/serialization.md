# Serialization libraries

The schema uses the names your decoder expects, and leaves out the properties it skips. Besides the kotlin declaration
name, the processor also reads the annotations of kotlinx.serialization, Moshi, Gson and Jackson. These are read by
their names, so it doesn't depend on any of them.

> [!TIP]
> Use the serialization annotations your project already does.

## What's read
| Library               | Renames a property or an enum entry | Leaves a property out  | Makes a property required        |
|-----------------------|-------------------------------------|------------------------|----------------------------------|
| kotlinx.serialization | `@SerialName("...")`                | `@Transient`           | `@Required`                      |
| Moshi                 | `@Json(name = "...")`               | `@Json(ignore = true)` |                                  |
| Gson                  | `@SerializedName("...")`            |                        |                                  |
| Jackson               | `@JsonProperty("...")`              | `@JsonIgnore`          | `@JsonProperty(required = true)` |

Properties are normally included in the schema as their Kotlin declaration name. For example:

```kotlin
@SchemaRoot
data class Account(
    val userId: String,
    val status: Status,
    val cache: String = "",
)
```

Will produce the `AccountSchema.GEMINI` schema as:

```json
{
  "type": "object",
  "properties": {
    "userId": {"type": "string"},
    "status": { "type": "string", "enum": ["OPEN", "CLOSED"]},
    "cache": {"type": "string"}
  },
  "required": ["userId", "status"]
}
```
However, using kotlinx.serialization name annotations:

```kotlin
@Serializable
@SchemaRoot
data class Account(
    @SerialName("user_id") val userId: String,
    val status: Status,
    @Transient val cache: String = "",
)

@Serializable
enum class Status {
    @SerialName("active") ACTIVE,
    @SerialName("closed") CLOSED,
}
```

`AccountSchema.GEMINI` is:

```json
{
  "type": "object",
  "properties": {
    "user_id": {"type": "string"},
    "status": {"type": "string", "enum": ["active", "closed"]}
  },
  "required": ["user_id", "status"]
}
```

## How they combine
All four libraries are read at once, with nothing to configure.

- **Names.** A property or an entry keeps its Kotlin name unless a library renames it. Libraries that rename it must
  agree: `@SerialName("id")` with `@JsonProperty("id")` is fine, for a class decoded by both, but two different names
  fail the build.
- **Left out.** A property is left out if any library skips it, or it's marked with `@SchemaExclude`.
- **Required.** A property is required if its constructor parameter has no default, it's marked with
  `@SchemaRequired`, or a library requires it. Renaming a property doesn't change whether it's required. This only
  matters in the dialects that have optional properties; see
  [Required and nullable properties](../concepts.md#required-and-nullable-properties).
- A property that is both left out and required, e.g. `@Transient` with `@SchemaRequired`, is left out.

### Where to put the annotations
Write them as you would for the library. The processor reads them on the property and, for a `val` or `var` of the
primary constructor, on its parameter, where Kotlin puts annotations like Jackson's `@JsonProperty`. Annotations on the
getter, written with `@get:`, aren't read.

## Enums
Each entry is written with its name, or the name a library gives it with the same annotations as properties.

Jackson's `@JsonValue` writes an enum as the value of one of its members instead:

```kotlin
enum class Status(@get:JsonValue val code: String) {
    ACTIVE("active"),
    CLOSED("closed"),
}
```

The values are the arguments of each entry, or what a function returns, which aren't known at compile time. So
`@JsonValue` on an enum fails the build. Name each entry with `@JsonProperty` instead:

```kotlin
enum class Status {
    @JsonProperty("active") ACTIVE,
    @JsonProperty("closed") CLOSED,
}
```

## What isn't read
The schema can only follow what's written on the class. Check the generated schema when you use any of these:

- **Naming strategies,** which rename every property, like Jackson's `PropertyNamingStrategies` and `@JsonNaming`,
  kotlinx.serialization's `JsonNamingStrategy`, or Gson's `FieldNamingPolicy`.
- **Custom serializers and adapters,** like `@Serializable(with = ...)`, Moshi and Gson type adapters, or Jackson's
  `@JsonSerialize`. The schema still describes the class, or the enum entries, as above. Enums with one will fail the
  build like `@JsonValue` does; see the [roadmap](../roadmap.md).
- **`@kotlin.jvm.Transient` and Java's `transient`.** Gson and Moshi skip these properties, but kotlinx.serialization
  doesn't, and the processor can't tell which library decodes the class. They're included; leave them out with
  `@SchemaExclude`, or with the library's own annotation.
- **Gson's `@Expose`,** whose effect depends on how the `Gson` instance is built. Leave properties out with
  `@SchemaExclude`.
- **Gson's `alternate` names,** which are only accepted when reading. The schema uses the main name.
- **Jackson's `@JsonIgnoreProperties` and `@JsonProperty(access = ...)`.**

## Errors
Names the libraries disagree on, two properties or entries with the same name in JSON, and `@JsonValue` enums fail the
build. See [Errors](errors.md#serialization).
