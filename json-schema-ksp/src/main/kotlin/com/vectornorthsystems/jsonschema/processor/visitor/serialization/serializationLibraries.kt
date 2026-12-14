package com.vectornorthsystems.jsonschema.processor.visitor.serialization

import com.google.devtools.ksp.processing.KSPLogger

/**
 * Returns the supported serialization libraries, together.
 *
 * @param logger Reports names the libraries disagree on.
 */
internal fun serializationLibraries(logger: KSPLogger) = CompositeSerializationLibrary(
    logger,
    KotlinxSerializationLibrary,
    MoshiLibrary,
    GsonLibrary,
    JacksonLibrary,
)
