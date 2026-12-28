package org.stansamples.bagses

interface MutableBagses : Bagses {
    override fun <T : Any> get(type: Class<T>, id: String): MutableBags<T>?
}
