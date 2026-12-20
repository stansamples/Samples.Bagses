package org.stansamples.bagses

interface Bags<T : Any> {
    fun get(id: Long): Bag<T>?
}
