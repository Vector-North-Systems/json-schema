package com.vectornorthsystems.jsonschema.processor.visitor.chain

/**
 * A link handler that provides `by` and `whenever`.
 */
@ChainOfResponsibilityDsl
interface LinkableHandler<T, R> {

    /**
     * A predicate.
     */
    val predicate: (T.() -> Boolean)

    /**
     * The handler of this link.
     */
    val handlerSupplier: () -> Handler<T, R>

    /**
     * Establishes the handler object.
     *
     * @param handlerSupplier A lambda that will supply the handler.
     */
    fun by(handlerSupplier: () -> Handler<T, R>)

    /**
     * Establishes the predicate fot this handler to consume the data.
     *
     * @param predicate A predicate that will receive the data.
     * It should return `true` if the data should be handled by this handler, `false` otherwise.
     */
    fun whenever(predicate: (T.() -> Boolean))
}