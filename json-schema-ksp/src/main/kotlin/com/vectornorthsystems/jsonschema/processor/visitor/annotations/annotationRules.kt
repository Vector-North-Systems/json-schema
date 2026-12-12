package com.vectornorthsystems.jsonschema.processor.visitor.annotations

import com.google.devtools.ksp.processing.KSPLogger

/**
 * Returns the annotation rules.
 *
 * @param logger The logger.
 */
internal fun annotationRules(logger: KSPLogger) = CompositeAnnotationRule(
    DescriptiveAnnotations(),
    FormatAnnotations(logger),
    ItemCountAnnotations(logger),
    RangeAnnotations(logger)
)