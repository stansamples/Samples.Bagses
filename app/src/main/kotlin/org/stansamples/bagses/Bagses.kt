package org.stansamples.bagses

interface Bagses {
    fun <T : Any> get(type: Class<T>, id: String): Bags<T>?
}
