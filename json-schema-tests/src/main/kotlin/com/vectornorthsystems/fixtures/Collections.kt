package com.vectornorthsystems.fixtures

import com.vectornorthsystems.jsonschema.SchemaRoot

/**
 * Every collection type produces an array, mutable or not.
 */
@SchemaRoot
data class Containers(
    val array: Array<String> = emptyArray(),
    val list: List<String> = emptyList(),
    val mutableList: MutableList<String> = mutableListOf(),
    val set: Set<Int> = emptySet(),
    val mutableSet: MutableSet<Int> = mutableSetOf(),
    val collection: Collection<Boolean> = emptyList(),
    val mutableCollection: MutableCollection<Boolean> = mutableListOf(),
    val iterable: Iterable<Double> = emptyList(),
    val mutableIterable: MutableIterable<Double> = mutableListOf(),
)

/**
 * Concrete collections produce an array too. ArrayList, HashSet and LinkedHashSet are type aliases of java.util classes
 * on the JVM, while kotlin.collections.ArrayDeque is a class of its own.
 */
@SchemaRoot
data class ConcreteContainers(
    val arrayList: ArrayList<String> = arrayListOf(),
    val hashSet: HashSet<Int> = hashSetOf(),
    val linkedHashSet: LinkedHashSet<Int> = linkedSetOf(),
    val arrayDeque: ArrayDeque<Boolean> = ArrayDeque(),
    val linkedList: java.util.LinkedList<String> = java.util.LinkedList(),
    val treeSet: java.util.TreeSet<String> = java.util.TreeSet(),
    val javaArrayDeque: java.util.ArrayDeque<Double> = java.util.ArrayDeque(),
)
