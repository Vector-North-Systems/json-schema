package com.vectornorthsystems.jsonschema.processor.visitor.chain


/**
 * A Chain of Responsibility.
 *
 * @param links The links of the chain.
 */
class Chain<T, R> private constructor(val links: List<LinkableHandler<T, R>>) {

    /**
     * Processes the data.
     *
     * @param data The data to process.
     * @throws IllegalArgumentException if no handler has been installed that can handle the data.
     */
    fun process(data: T): R {
        return links.firstOrNull { it.predicate(data) }
            ?.handlerSupplier
            ?.invoke()
            ?.process(data)
            ?: throw IllegalArgumentException("No handler set up to handle: $data")
    }

    companion object : ChainBuilder {

        /**
         * Builds a chain to process elements of type [T] returning [R].
         *
         * @param T the data type the chain will handle.
         * @param R the result of the handling operation.
         * @param handlingContentCreator A creator of [HandlingContext]s, which supplies a new one each time.
         * @param handlingContextConsumer A consumer that passes a context to call [CompositeHandlerLink.handle] on.
         */
        override fun <T, R> chainOf(
            handlingContentCreator: () -> HandlingContext<T, R>,
            handlingContextConsumer: HandlingContext<T, R>.() -> Unit
        ): Chain<T, R> {
            // Build a handling context and pass it to the DSL calling code.
            with(handlingContentCreator()) {
                handlingContextConsumer(this)
                // Return a chain formed by the context links.
                return Chain(links)
            }
        }
    }
}