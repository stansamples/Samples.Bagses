package org.stansamples.bagses

import org.stanjavax.bytes.hex
import java.security.MessageDigest

internal class FinalBagses private constructor(
    private val map: Map<String, MutableBags<*>>,
) : MutableBagses {
    override fun <T : Any> get(type: Class<T>, id: String): MutableBags<T>? {
        val md = MessageDigest.getInstance("sha256")
        md.update(id.toByteArray())
        md.update(type.name.toByteArray())
        val key = md.digest().copyOf(8).hex()
        val bags = map[key] ?: return null
        return bags as MutableBags<T>
    }

    companion object {
        inline fun <reified T : Any> create(
            id: String,
            noinline encoder: (T) -> ByteArray,
            noinline decoder: (ByteArray) -> T,
        ): MutableBagses {
            val md = MessageDigest.getInstance("sha256")
            md.update(id.toByteArray())
            md.update(T::class.java.name.toByteArray())
            val key = md.digest().copyOf(8).hex()
            val bags = FilesBags(
                key = key,
                encoder = encoder,
                decoder = decoder,
            )
            return FinalBagses(map = mapOf(key to bags))
        }
    }
}
