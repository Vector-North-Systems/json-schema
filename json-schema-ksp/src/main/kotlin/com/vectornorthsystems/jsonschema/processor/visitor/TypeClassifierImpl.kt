package com.vectornorthsystems.jsonschema.processor.visitor

import com.google.devtools.ksp.symbol.*
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Chain
import com.vectornorthsystems.jsonschema.processor.visitor.chain.Chain.Companion.chainOf
import com.vectornorthsystems.jsonschema.processor.visitor.classifier.*

internal class TypeClassifierImpl : TypeClassifier {

    override fun classify(type: KSType): TypeShape = chain.process(type)

    private companion object {

        private val KSType.qualifiedName: String?
            get() = declaration.qualifiedName?.asString()

        private val KSType.classDeclaration: KSClassDeclaration?
            get() = declaration as? KSClassDeclaration

        /**
         * The handlers are tried in order, so each one can rely on the earlier ones not having matched.
         */
        private val chain: Chain<KSType, TypeShape> = chainOf {
            handle {
                // Resolve type aliases
                by { TypeAliasHandler }
                whenever { declaration is KSTypeAlias }
            }

            handle {
                // Type parameters aren't supported.
                by { TypeParameterHandler }
                whenever { declaration is KSTypeParameter }
            }

            handle {
                // Primitive types including (primitive type) arrays
                by { PrimitiveHandler }
                whenever { PrimitiveHandler.canHandle(this) }
            }

            handle {
                // Enum support
                by { EnumHandler }
                whenever { classDeclaration?.classKind == ClassKind.ENUM_CLASS }
            }

            handle {
                // Array support
                by { CollectionHandler }
                whenever { declaration.isArray() }
            }

            handle {
                // Additional Properties support
                by { MapHandler }
                whenever { declaration.isMap() }
            }

            handle {
                by { AnyHandler }
                whenever { qualifiedName == "kotlin.Any" }
            }

            handle {
                // We expect the element to be of a class kind.
                by { NonClassHandler }
                whenever { classDeclaration == null }
            }

            handle {
                by { AbstractTypeHandler }
                whenever {
                    val declaration = classDeclaration!!
                    declaration.classKind == ClassKind.INTERFACE ||
                            Modifier.SEALED in declaration.modifiers ||
                            Modifier.ABSTRACT in declaration.modifiers
                }
            }

            handle {
                // Known library types for which the most common serialization representation doesn't match the fields.
                // Checked before value classes, so that e.g. Duration isn't described by the Long it wraps.
                by { LibraryTypeHandler }
                whenever { KnownLibraryTypes.matchesAny(qualifiedName) }
            }

            handle {
                // Value classes are serialized as their underlying value, so they're described by its type.
                by { ValueClassHandler }
                whenever {
                    val modifiers = classDeclaration!!.modifiers
                    Modifier.VALUE in modifiers || Modifier.INLINE in modifiers
                }
            }

            handle {
                // Any other class is described by its properties.
                by { ObjectHandler }
                whenever { true }
            }
        }
    }
}
