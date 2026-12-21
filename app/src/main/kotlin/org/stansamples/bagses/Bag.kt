package org.stansamples.bagses

import java.time.Instant
import java.util.Objects

class Bag<T : Any>(
    val created: Instant,
    val id: Long,
    val updated: Instant,
    val value: T,
) {
    override fun equals(other: Any?): Boolean {
        return when (other) {
            is Bag<*> -> created == other.created && id == other.id && updated == other.updated && value == other.value
            else -> false
        }
    }

    override fun hashCode(): Int {
        return Objects.hash(
            created,
            id,
            updated,
            value,
        )
    }

    override fun toString(): String {
        return "Bag(created: $created, id: $id, updated: $updated, value: ${value::class.java.simpleName})"
    }

    fun copy(updated: Instant, value: T): Bag<T> {
        return Bag(
            created = created,
            id = id,
            updated = updated,
            value = value,
        )
    }
}
