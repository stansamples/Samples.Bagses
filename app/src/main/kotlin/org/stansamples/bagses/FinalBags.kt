package org.stansamples.bagses

import java.util.Random

internal class FinalBags<T : Any> : MutableBags<T> {
    private val bags = mutableListOf<Bag<T>>()

    override fun add(value: T): Bag<T> {
        val bag = Bag(
            created = System.currentTimeMillis(),
            id = Random().nextLong(),
            value = value,
        )
        bags.add(bag)
        return bag
    }

    override fun delete(id: Long): Boolean {
        for (i in bags.indices) {
            val bag = bags[i]
            if (bag.id == id) {
                bags.removeAt(i)
                return true
            }
        }
        return false
    }

    override fun update(id: Long, value: T) {
        for (i in bags.indices) {
            val bag = bags[i]
            if (bag.id == id) {
                bags[i] = bag.copy(value = value)
                return
            }
        }
    }

    override fun get(id: Long): Bag<T>? {
        return bags.firstOrNull { it.id == id }
    }
}
