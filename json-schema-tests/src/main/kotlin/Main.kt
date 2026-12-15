import com.vectornorthsystems.samples.providers.Gemini
import com.vectornorthsystems.samples.providers.Model
import com.vectornorthsystems.samples.providers.OpenAi
import com.vectornorthsystems.samples.classifyLibrary
import com.vectornorthsystems.samples.extractCatalog
import com.vectornorthsystems.samples.extractCategory
import com.vectornorthsystems.samples.extractConference
import com.vectornorthsystems.samples.extractDescribedCategory
import com.vectornorthsystems.samples.extractFeaturingCategory
import com.vectornorthsystems.samples.extractListedCategory
import com.vectornorthsystems.samples.extractOptionalPromotingCategory
import com.vectornorthsystems.samples.extractPromotingCategory
import com.vectornorthsystems.samples.extractPublication
import com.vectornorthsystems.samples.extractRecipe
import com.vectornorthsystems.samples.extractScoreboard
import com.vectornorthsystems.samples.extractShipment
import com.vectornorthsystems.samples.extractStockItem
import kotlinx.coroutines.delay
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.seconds

/**
 * The samples, by the name that selects them on the command line.
 */
val samples: Map<String, suspend (Model) -> Unit> = mapOf(
    "library" to ::classifyLibrary,
    "publication" to ::extractPublication,
    "recipe" to ::extractRecipe,
    "shipment" to ::extractShipment,
    "conference" to ::extractConference,
    "stock" to ::extractStockItem,
    "scoreboard" to ::extractScoreboard,
    "category" to ::extractCategory,
    "category-nullable" to ::extractPromotingCategory,
    "category-described" to ::extractDescribedCategory,
    "category-optional" to ::extractOptionalPromotingCategory,
    "category-defs" to ::extractCatalog,
    "category-through-list" to ::extractListedCategory,
    "category-through-optional" to ::extractFeaturingCategory,
)

/**
 * The models that run the samples, by the name that selects them with `--model`.
 */
val models: Map<String, () -> Model> = mapOf(
    "gemini" to { Gemini(apiKey = apiKey("GEMINI_API_KEY")) },
    "openai" to { OpenAi(apiKey = apiKey("OPENAI_API_KEY")) },
)

/**
 * Runs the samples named in [args], or all of them, with the model chosen by `--model`, Gemini by default.
 *
 * Run them all with Gemini:
 *   GEMINI_API_KEY=... ./gradlew :json-schema-tests:run
 *
 * Or only some of them:
 *   GEMINI_API_KEY=... ./gradlew :json-schema-tests:run --args="recipe publication library"
 *
 * Or with OpenAI, as `--model=openai` or `--model openai`:
 *   OPENAI_API_KEY=... ./gradlew :json-schema-tests:run --args="--model=openai recipe"
 *
 * A sample that fails doesn't stop the others: a provider may reject one schema and accept the rest. The failures are
 * listed at the end, and the exit code is 1 if there are any.
 */
suspend fun main(args: Array<String>) {
    val arguments = Arguments.parse(args)
    val unknown = arguments.samples.filterNot { it in samples }
    require(unknown.isEmpty()) { "Unknown samples: $unknown. Choose from: ${samples.keys}" }
    val selected = if (arguments.samples.isEmpty()) samples else samples.filterKeys { it in arguments.samples }
    val createModel = models[arguments.model] ?: error("Unknown model: ${arguments.model}. Choose from: ${models.keys}")

    println("== Running ${selected.size} samples with ${arguments.model}")
    // Use the model to run the selected samples, keeping the ones that fail.
    val failures = mutableMapOf<String, Throwable>()
    createModel().use { model ->
        selected.forEach { (name, sample) ->
            println("== $name")
            try {
                sample(model)
                delay(1.seconds)
            } catch (e: Exception) {
                // A rejected schema, or an answer that doesn't decode.
                failures[name] = e
                println("FAILED: $e")
            } catch (e: AssertionError) {
                // An answer that decodes, but isn't what the sample expects.
                failures[name] = e
                println("FAILED: $e")
            }
        }
    }

    println("== ${selected.size - failures.size} of ${selected.size} samples passed")
    if (failures.isNotEmpty()) {
        failures.forEach { (name, failure) -> println("$name: $failure") }
        exitProcess(1)
    }
}

/**
 * The command line: the model, and the samples to run.
 *
 * @property model The name of the model, from `--model=name` or `--model name`.
 * @property samples The names of the samples, empty to run them all.
 */
class Arguments(val model: String, val samples: List<String>) {
    companion object {
        private const val MODEL = "--model"

        /**
         * Parses [args], failing on an option other than `--model`, so a misspelled one isn't silently ignored.
         */
        fun parse(args: Array<String>): Arguments {
            var model = "gemini"
            val samples = mutableListOf<String>()
            val remaining = args.iterator()

            for (arg in remaining) when {
                arg == MODEL -> model = if (remaining.hasNext()) remaining.next() else error("$MODEL needs a model name")
                arg.startsWith("$MODEL=") -> model = arg.removePrefix("$MODEL=")
                arg.startsWith("-") -> error("Unknown option: $arg. Only $MODEL is supported")
                else -> samples += arg
            }

            return Arguments(model, samples)
        }
    }
}

/**
 * The API key in the environment variable [name].
 */
private fun apiKey(name: String): String = System.getenv(name) ?: error("Set $name to run the samples with this model")
