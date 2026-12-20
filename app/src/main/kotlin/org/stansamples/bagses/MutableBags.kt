package org.stansamples.bagses

interface MutableBags<T : Any> : Bags<T> {
    fun add(value: T): Bag<T>
    fun delete(id: Long)
    fun update(id: Long, value: T)
}
