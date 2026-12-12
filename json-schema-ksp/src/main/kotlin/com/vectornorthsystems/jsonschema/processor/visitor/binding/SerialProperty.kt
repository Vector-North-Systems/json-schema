package com.vectornorthsystems.jsonschema.processor.visitor.binding

/**
 * A property in its serial representation.
 */
internal data class SerialProperty(
    /**
     * The name of this property.
     */
    val name: String,
    /**
     * This property should be excluded.
     */
    val excluded: Boolean,
    /**
     * This property should be marked as required.
     */
    val required: Boolean
)
