package com.vectornorthsystems.jsonschema.processor.visitor

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.*
import com.google.devtools.ksp.visitor.KSDefaultVisitor
import com.vectornorthsystems.jsonschema.SchemaRoot
import com.vectornorthsystems.jsonschema.processor.PrimitiveType
import com.vectornorthsystems.jsonschema.processor.getQualifiedName
import com.vectornorthsystems.jsonschema.processor.node.*
import com.vectornorthsystems.jsonschema.processor.visitor.annotations.AnnotationRule
import com.vectornorthsystems.jsonschema.processor.visitor.binding.SerialBinding


/**
 * A visitor that walks the hierarchy and produces the tree of properties and types using [com.vectornorthsystems.jsonschema.processor.node.Node].
 */
internal class SchemaVisitor(
    val annotationRule: AnnotationRule,
    val serialBinding: SerialBinding,
    val typeClassifier: TypeClassifier,
    val logger: KSPLogger,
) : KSDefaultVisitor<Node, Node>() {

    private companion object {
        /**
         *  How many objects deep a schema can nest, well beyond any real usable hierarchy but short of a stack overflow.
         */
        const val MAX_DEPTH = 32
    }

    /**
     * The objects being built, by type, to find types that contain themselves.
     */
    private val inProgress = mutableMapOf<String, ObjectNode>()

    /**
     * Finished types, for memoization purposes.
     * This ensures a new ref is not created for the same type.
     */
    private val built = mutableMapOf<String, ObjectNode>()

    /**
     * Names taken in `$defs`. Two classes with the same simple name get distinct definitions.
     */
    private val defNames = mutableSetOf<String>()

    override fun defaultHandler(node: KSNode, data: Node): Node {
        logger.warn("Unhandled node type: ${node::class.simpleName} for $node")

        return data
    }

    /**
     * Visits the [SchemaRoot] class.
     * Nested classes are built from their types instead, see [schemaFor].
     */
    override fun visitClassDeclaration(
        classDeclaration: KSClassDeclaration,
        data: Node
    ): Node {
        return objectSchemaFor(
            declaration = classDeclaration,
            type = classDeclaration.asStarProjectedType(),
            isRoot = true
        )
    }

    /**
     * Returns the schema node of a class's properties, or a reference to it if it's an already known type.
     *
     * @param declaration The KSP declaration.
     * @param type: The type.
     * @param isRoot Whether it is the root element or not.
     */
    private fun objectSchemaFor(declaration: KSClassDeclaration, type: KSType, isRoot: Boolean = false): Node {
        // Check if this type is already in progress or otherwise known.
        val key = type.key()
        (inProgress[key] ?: built[key])?.let { return referenceTo(it) }

        // Generic types can nest without ever repeating, e.g. a Box<T> holding a Box<List<T>>.
        if (inProgress.size >= MAX_DEPTH) {
            logger.error("$type is nested more than $MAX_DEPTH objects deep", declaration)

            return PrimitiveNode(PrimitiveType.STRING)
        }

        // New node in progress
        val objectNode = ObjectNode(name = declaration.simpleName.asString(), isRoot = isRoot)
        inProgress[key] = objectNode
        // Obtain the list of properties with default values. Used below.
        val withoutDefault = declaration.parametersWithoutDefault()
        declaration.getAllProperties()
            // Only properties with a backing field hold data, computed ones aren't serialized.
            .filter { it.hasBackingField }
            .mapNotNullTo(objectNode.properties) {
                // Build the node properties.
                propertySchemaFor(
                    property = it,
                    containingType = type,
                    hasNoDefault = it.simpleName.asString() in withoutDefault
                )
            }
        reportDuplicateNames(objectNode, declaration)
        inProgress.remove(key)
        built[key] = objectNode

        return objectNode
    }

    /**
     * Builds the schema [Node] of [property] as a member of [containingType].
     *
     * Type parameters are replaced with the type arguments of the containing type.
     * @param property The native property declaration to build.
     * @param containingType The type of the property.
     * @param hasNoDefault Passed on to [SerialBinding].
     * @return A [PropertyNode], null if excluded.
     */
    private fun propertySchemaFor(
        property: KSPropertyDeclaration,
        containingType: KSType,
        hasNoDefault: Boolean
    ): PropertyNode? {
        val serialProperty = serialBinding.property(property, hasNoDefault)
        // Filter properties marked to be excluded.
        if (serialProperty.excluded) {
            return null
        }

        // Build the schema of the property's type first.
        val propertyTypeSchema = schemaFor(type = property.asMemberOf(containingType), symbol = property)

        // New node with the obtained schema.
        val propertyNode = PropertyNode(
            name = serialProperty.name,
            declaration = propertyTypeSchema,
            source = property,
            required = serialProperty.required
        )

        // Apply annotation rules
        annotationRule.apply(property, propertyNode)

        return propertyNode
    }

    /**
     * The schema of [type]: a primitive, an array of its element type, or an object with its properties.
     *
     * @param type The type to build the node for
     * @param symbol Where errors are reported.
     *
     * @return A new [Node] of the corresponding type.
     */
    private fun schemaFor(type: KSType, symbol: KSNode): Node {
        val schema = nonNullSchemaFor(type, symbol)
        // A type alias can be nullable itself, or be used as nullable.
        schema.nullable = schema.nullable || type.isMarkedNullable

        return schema
    }

    private fun nonNullSchemaFor(type: KSType, symbol: KSNode): Node =
        when (val shape = typeClassifier.classify(type)) {
            is TypeShape.Alias -> schemaFor(type = shape.target, symbol = symbol)
            is TypeShape.Primitive -> PrimitiveNode(shape.type).apply { minimum = shape.minimum }
            is TypeShape.PrimitiveCollection -> primitiveArraySchemaFor(shape.qualifiedName)
            is TypeShape.EnumOf -> enumSchemaFor(shape, type, symbol)
            is TypeShape.Collection -> ArrayNode(schemaFor(type = shape.element, symbol = symbol))
            is TypeShape.MapOf -> mapSchemaFor(shape, type, symbol)
            is TypeShape.Value -> schemaFor(type = shape.underlying, symbol = symbol)
            is TypeShape.Object -> objectSchemaFor(shape.declaration, type.makeNotNullable())
            is TypeShape.Unsupported -> unsupported(shape.reason, symbol)
        }

    /**
     * Produces a primitive string with the values of the enum's entries, as the serialization libraries write them.
     *
     * An enum whose values the libraries take from elsewhere, such as Jackson's `@JsonValue`, is an error.
     */
    private fun enumSchemaFor(shape: TypeShape.EnumOf, type: KSType, symbol: KSNode): Node {
        val declaration = type.declaration as KSClassDeclaration
        serialBinding.customEnumValues(declaration)?.let { reason -> return unsupported(reason, symbol) }

        val values = shape.entries.map { entry -> entry to serialBinding.enumEntryName(entry) }
        reportDuplicateEnumEntries(values, declaration)

        return PrimitiveNode(PrimitiveType.STRING, values.map { (_, value) -> value })
    }

    private fun primitiveArraySchemaFor(qualifiedName: String): Node =
        ArrayNode(PrimitiveNode(knownPrimitiveArrayTypes.getValue(qualifiedName)))

    private fun mapSchemaFor(shape: TypeShape.MapOf, type: KSType, symbol: KSNode): Node {
        // JSON object keys are always strings.
        if (shape.key.declaration.qualifiedName?.asString() != getQualifiedName<String>()) {
            logger.error("Map keys must be String, found ${shape.key} in $type", symbol)
        }

        return MapNode(declaration = schemaFor(type = shape.value, symbol = symbol), source = symbol)
    }

    /**
     * Marks [target] as referenced, naming it in `$defs` unless it's the root (`#`), and points to it.
     */
    private fun referenceTo(target: ObjectNode): RefNode {
        if (!target.referenced) {
            target.referenced = true
            if (!target.isRoot) {
                target.defName = generateUniqueDefName(target.name)
            }
        }

        return RefNode(target)
    }

    /**
     * Reports [reason] as an error, and returns a placeholder so processing continues and
     * reports any other errors too.
     */
    private fun unsupported(reason: String, symbol: KSNode): Node {
        logger.error("No schema for this property: $reason", symbol)

        return PrimitiveNode(PrimitiveType.STRING)
    }

    /**
     * Generates a unique ref name.
     */
    private fun generateUniqueDefName(name: String): String {
        var candidate = name
        var suffix = 2
        while (!defNames.add(candidate)) {
            candidate = "$name${suffix++}"
        }
        return candidate
    }


    /**
     * Reports properties of [objectNode] that have the same name in JSON, which serial names can cause.
     * For example:
     * ```
     * val a
     * // and
     * @SerialName("a")
     * val b
     * ```
     * An object can't have the same key twice.
     *
     * @param objectNode The object, with its properties.
     * @param declaration The class, where the error is reported.
     */
    private fun reportDuplicateNames(objectNode: ObjectNode, declaration: KSClassDeclaration) {
        objectNode.properties
            .groupBy { it.name }
            .filterValues { it.size > 1 }
            .forEach { (name, properties) ->
                val declared = properties.joinToString { (it.source as? KSDeclaration)?.simpleName?.asString() ?: name }
                logger.error("Properties $declared are all named '$name' in JSON", declaration)
            }
    }

    /**
     * Reports entries of an enum that have the same value in JSON, which serial names can cause.
     *
     * @param enumEntries The entries, with their values.
     * @param declaration The enum class, where the error is reported.
     */
    private fun reportDuplicateEnumEntries(
        enumEntries: List<Pair<KSClassDeclaration, String>>,
        declaration: KSClassDeclaration
    ) {
        enumEntries.groupBy { it.second }
            .filterValues { it.size > 1 }
            .forEach { (name, enumEntries) ->
                val declared = enumEntries.joinToString { (entry, _) -> entry.simpleName.asString() }
                logger.error("Enum entries $declared are all named '$name' in JSON", symbol = declaration)
            }
    }
}
