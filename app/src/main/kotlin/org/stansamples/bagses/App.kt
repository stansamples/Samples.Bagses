package org.stansamples.bagses

fun main() {
    val bagses = FinalBagses.create(FilesBags(String::class.java, encoder = {it.toByteArray()}, decoder = ::String))
    val strings = bagses.get(String::class.java) ?: TODO()
    val id = strings.add("foo").id
    println("id: $id")
    println("value: ${strings.get(id = id)?.value}")
    val updated = strings.update(id = id, value = "bar") ?: TODO()
    println("updated: $updated")
    println("new: ${strings.get(id = id)?.value}")
    if (!strings.delete(id = id)) TODO()
    if (strings.get(id = id) != null) TODO()
}
