package org.stansamples.bagses

data class Bag<T : Any>(
    val created: Long,
    val id: Long,
    val updated: Long,
    val value: T,
)
