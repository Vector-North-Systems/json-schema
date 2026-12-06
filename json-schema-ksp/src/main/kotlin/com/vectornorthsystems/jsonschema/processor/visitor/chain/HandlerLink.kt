package com.vectornorthsystems.jsonschema.processor.visitor.chain

/**
 * A handling link in the chain.
 *
 * Exposes the [by] and [whenever] clauses.
 */
@ChainOfResponsibilityDsl
class HandlerLink<T, R> : LinkableHandler<T, R> {

    override lateinit var predicate: (T.() -> Boolean)

    override lateinit var handlerSupplier: () -> Handler<T, R>

    /**
     * Specifies the handler that will process the data when the associate predicate is true.
     *
     * @param handlerSupplier A function that will provide the handler.
     */
    override fun by(handlerSupplier: () -> Handler<T, R>) {
        if (this::handlerSupplier.isInitialized) {
            throw IllegalArgumentException("Can't have more than one 'by' clause!")
        }

        this.handlerSupplier = handlerSupplier
    }

    /**
     * Specifies the predicate that needs to be true for this handler to consume (process) the data.
     *
     * When the predicate evaluates to true, the [Handler] in the associated
     * `handle` clause will be used to process the data.
     *
     * @param predicate A function that will receive the data and evaluate it,
     * returning `true` if it should be handled, `false` otherwise.
     */
    override fun whenever(predicate: (T.() -> Boolean)) {
        if (this::predicate.isInitialized) {
            throw IllegalArgumentException("Can't have more than one 'whenever' clause!")
        }

        this.predicate = predicate
    }
}