package com.vectornorthsystems.jsonschema.processor.visitor.chain

/**
 * A context that supports handling.
 */
@ChainOfResponsibilityDsl
interface HandlingContext<T, R> {

    /**
     * A list of the links on the chain.
     */
    val links: MutableList<LinkableHandler<T, R>>

    /**
     * Establishes `whenever` [T] is processed `by`.
     *
     * @param handlerLinkConsumer A consumer of a handler link.
     */
    fun handle(handlerLinkConsumer: LinkableHandler<T, R>.() -> Unit)
}