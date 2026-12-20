package org.stansamples.bagses

data class Bag<T : Any>(
    val created: Long,
    val id: Long,
    val value: T,
)
