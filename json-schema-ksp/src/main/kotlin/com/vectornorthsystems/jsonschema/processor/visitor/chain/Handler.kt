package com.vectornorthsystems.jsonschema.processor.visitor.chain

/**
 * A handler in a chain.
 */
interface Handler<T, R> {
    /**
     * Handles the data or passes it along.
     */
    fun process(value: T): R
}