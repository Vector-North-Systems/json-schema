package com.vectornorthsystems.jsonschema.processor.visitor.chain


/**
 * A chain builder definition.
 */
interface ChainBuilder {
    /**
     * Builds a chain to handle T.
     *
     * @param T the data the chain will process.
     * @param R the result of the handling operation.
     * @param handlingContentCreator A creator of [HandlingContext]s, which supplies a new one each time.
     * @param handlingContextConsumer A consumer that passes a context to call [CompositeHandlerLink.handle] on.
     */
    fun <T, R> chainOf(
        handlingContentCreator: () -> HandlingContext<T, R> = { CompositeHandlerLink { HandlerLink() } },
        handlingContextConsumer: HandlingContext<T, R>.() -> Unit
    ): Chain<T, R>
}