package org.stansamples.bagses

data class Bag<T : Any>(
    val id: Long,
    val value: T,
)
