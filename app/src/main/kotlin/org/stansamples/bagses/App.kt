package org.stansamples.bagses

fun main() {
    val bagses = FinalBagses.create(id = "strings", encoder = {it.toByteArray()}, decoder = ::String)
    val bags = bagses.get(String::class.java, id = "strings") ?: TODO("no bags")
    val id = bags.add("foo:${System.currentTimeMillis()}").id
    println("id: $id")
    val bag = bags.get(id = id) ?: TODO("no bag")
    println("value: ${bag.value}")
    val updated = bags.update(id = id, value = "bar") ?: TODO("no updated")
    println("updated: $updated")
    println("new: ${bags.get(id = id)?.value}")
    if (!bags.delete(id = id)) TODO()
    if (bags.get(id = id) != null) TODO()
}
