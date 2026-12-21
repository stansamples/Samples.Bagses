package org.stansamples.bagses

import java.time.Instant

interface MutableBags<T : Any> : Bags<T> {
    fun add(value: T): Bag<T>
    fun delete(id: Long): Boolean
    fun update(id: Long, value: T): Instant?
}
