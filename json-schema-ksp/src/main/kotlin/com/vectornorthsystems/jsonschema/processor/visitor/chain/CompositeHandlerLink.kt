package com.vectornorthsystems.jsonschema.processor.visitor.chain

/**
 * A place where multiple handling statements can be added.
 *
 * @param linkableHandlerProducer A function that produces new [LinkableHandler]s.
 */
@ChainOfResponsibilityDsl
class CompositeHandlerLink<T, R>(
    private val linkableHandlerProducer: () -> LinkableHandler<T, R>
) : HandlingContext<T, R> {

    override val links: MutableList<LinkableHandler<T, R>> = mutableListOf()

    override fun handle(handlerLinkConsumer: LinkableHandler<T, R>.() -> Unit) {
        links.add(linkableHandlerProducer().apply(handlerLinkConsumer))
    }
}