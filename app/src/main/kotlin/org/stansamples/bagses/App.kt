package org.stansamples.bagses

fun main() {
    val bagses = FinalBagses.create(FilesBags(String::class.java, encoder = {it.toByteArray()}, decoder = ::String))
    val strings = bagses.get(String::class.java) ?: TODO("no strings")
    val id = strings.add("foo:${System.currentTimeMillis()}").id
    println("id: $id")
    val bag = strings.get(id = id) ?: TODO("no bag")
    println("value: ${bag.value}")
    val updated = strings.update(id = id, value = "bar") ?: TODO("no updated")
    println("updated: $updated")
    println("new: ${strings.get(id = id)?.value}")
    if (!strings.delete(id = id)) TODO()
    if (strings.get(id = id) != null) TODO()
}
