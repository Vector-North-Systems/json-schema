package com.vectornorthsystems.jsonschema.processor

import com.google.devtools.ksp.processing.KSPLogger
import com.vectornorthsystems.jsonschema.processor.visitor.SchemaVisitor
import com.vectornorthsystems.jsonschema.processor.visitor.TypeClassifierImpl
import com.vectornorthsystems.jsonschema.processor.visitor.annotations.annotationRules
import com.vectornorthsystems.jsonschema.processor.visitor.binding.SerialBindingImpl
import com.vectornorthsystems.jsonschema.processor.visitor.serialization.serializationLibraries

internal class SchemaVisitorFactoryImpl : SchemaVisitorFactory {
    /**
     * Returns a new [SchemaVisitor]
     * @param logger the logger.
     */
    override fun invoke(logger: KSPLogger) = SchemaVisitor(
        annotationRule = annotationRules(logger),
        serialBinding = SerialBindingImpl(serializationLibraries(logger)),
        typeClassifier = TypeClassifierImpl(),
        logger = logger
    )
}