package org.stansamples.bagses

import java.time.Instant

data class Bag<T : Any>(
    val created: Instant,
    val id: Long,
    val updated: Instant,
    val value: T,
)
