package org.stansamples.bagses

fun main() {
    val bagses = FinalBagses.create(bags = FinalBags<String>())
    val strings = bagses.get(String::class.java) ?: TODO()
    val id = strings.add("foo").id
    println("id: $id")
    println("value: ${strings.get(id = id)?.value}")
    strings.update(id = id, value = "bar")
    println("updated: ${strings.get(id = id)?.value}")
    strings.delete(id = id)
    if (strings.get(id = id) != null) TODO()
}
