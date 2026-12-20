package org.stansamples.bagses

internal class FinalBagses private constructor(
    private val map: Map<Class<*>, MutableBags<*>>,
) : MutableBagses {
    override fun <T : Any> get(type: Class<T>): MutableBags<T>? {
        val bags = map[type] ?: return null
        return bags as MutableBags<T>
    }

    companion object {
        inline fun <reified T : Any> create(bags: MutableBags<T>): MutableBagses {
            return FinalBagses(map = mapOf(T::class.java to bags))
        }
    }
}
