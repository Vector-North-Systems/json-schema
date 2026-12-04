# 0004: Typed schemas

**Status:** Draft

## Motivation
A generated schema is a plain `String`, so nothing ties it to the class it describes. Pairing the wrong schema with the
wrong class compiles fine and fails at runtime:

```kotlin
val output = client.generate(input, PublicationSchema.OPENAI)   // meant DeliciousRecipeSchema
val recipe = Json.decodeFromString<DeliciousRecipe>(output)    // JsonDecodingException: unknown key 'title'
```

The model followed the schema it was given, so the failure only shows up after a paid API call, as a decoding error
that points at the response rather than at the mistake. Since the library generates both sides from one class, it can
rule this out at compile time.

## Proposal
Each generated object implements a small interface, typed with its root class:

```kotlin
// Annotations module, next to SchemaTarget
interface SchemaOf<T> {
    val targets: Set<SchemaTarget>
    fun getOrNull(target: SchemaTarget): String?
    operator fun get(target: SchemaTarget): String
}
```

```kotlin
// Generated
object DeliciousRecipeSchema : SchemaOf<DeliciousRecipe> {
    const val GEMINI: String = """..."""
    const val OPENAI: String = """..."""
    override val targets: Set<SchemaTarget> = setOf(SchemaTarget.GEMINI, SchemaTarget.OPENAI)
    override fun getOrNull(target: SchemaTarget): String? = when (target) { ... }
    override operator fun get(target: SchemaTarget): String = ...
}
```

`T` isn't used by the interface's members; it only carries the root class, so helpers can tie the schema to the
decoded type:

```kotlin
suspend inline fun <reified T> HttpClient.generate(input: String, schema: SchemaOf<T>, target: SchemaTarget): T =
    Json.decodeFromString(generateText(input, schema[target], target))

val recipe = client.generate(input, DeliciousRecipeSchema, SchemaTarget.OPENAI)   // a DeliciousRecipe
val wrong: DeliciousRecipe = client.generate(input, PublicationSchema, SchemaTarget.OPENAI)   // compile error
```

The library ships only the interface. Helpers like `generate` stay in users' code, or in the samples, because they
depend on a decoder and an HTTP client.

### Build errors
None new.

## Decoding
Unchanged: the interface carries no serializer, so it works with any decoder. A `reified` helper gets the serializer
from `T`, as in the example. The annotations module gains no dependency.

## Provider support
Unaffected: the schemas are the same strings.

## Implementation notes
- Builds on the generated objects from the OpenAI plan's phase 1: `targets`, `getOrNull` and `get` already exist and
  become overrides.
- `SchemaOf` lives in the annotations module, which is already a runtime dependency for `SchemaTarget`.
- Tests: a sample helper like the one above, and a compile-time check that a mismatched pair doesn't compile (a
  commented example in the docs is enough; a compile test isn't needed).

## Alternatives considered
- **Generated decode functions,** e.g. `DeliciousRecipeSchema.decode(text)`. Ties the generated code to
  kotlinx.serialization, which the library deliberately doesn't depend on.
- **A schema property on the class,** e.g. `DeliciousRecipe.schema`. An extension on the companion only works when the
  class declares a companion object, which the processor can't add.
- **A reified lookup,** `schemaOf<DeliciousRecipe>()`. Needs a registry of every root across modules, built at runtime
  or with reflection, which the library avoids.

## Open questions
- **Name:** `SchemaOf<T>` reads well at the use site (`schema: SchemaOf<T>`). `JsonSchema<T>` is clearer but clashes
  with the package name and with other libraries' types.
- **Variance:** should it be `SchemaOf<out T>`, so a `SchemaOf<Dog>` is accepted where a `SchemaOf<Animal>` is
  expected? Decoding a `Dog` response as an `Animal` usually fails, so invariant is the safer start.
- **The constants stay plain strings.** `DeliciousRecipeSchema.OPENAI` passed directly to an untyped helper still loses
  the check. That's acceptable: the typed path is opt-in, and the docs should show it first.
