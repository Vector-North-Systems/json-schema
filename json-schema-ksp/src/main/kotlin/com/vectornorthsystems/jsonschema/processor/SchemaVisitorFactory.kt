package com.vectornorthsystems.jsonschema.processor

import com.google.devtools.ksp.processing.KSPLogger
import com.vectornorthsystems.jsonschema.processor.visitor.SchemaVisitor

/**
 * Constructs [SchemaVisitor]s.
 */
internal fun interface SchemaVisitorFactory {
    /**
     * Returns a new [SchemaVisitor]
     * @param logger the logger.
     */
    operator fun invoke(logger: KSPLogger): SchemaVisitor
}