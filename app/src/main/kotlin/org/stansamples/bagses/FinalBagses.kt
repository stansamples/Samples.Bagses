package org.stansamples.bagses

import java.security.MessageDigest

internal class FinalBagses private constructor(
    private val map: Map<Long, MutableBags<*>>,
) : MutableBagses {
    override fun <T : Any> get(type: Class<T>, id: String): MutableBags<T>? {
        val md = MessageDigest.getInstance("sha256")
        md.update(id.toByteArray())
        md.update(type.name.toByteArray())
        val key = md.digest().copyOf(8).readLong()
        val bags = map[key] ?: return null
        return bags as MutableBags<T>
    }

    companion object {
        private fun ByteArray.readLong(index: Int = 0): Long {
            return get(index).toLong().and(0xff).shl(56)
                .or(get(index + 1).toLong().and(0xff).shl(48))
                .or(get(index + 2).toLong().and(0xff).shl(40))
                .or(get(index + 3).toLong().and(0xff).shl(32))
                .or(get(index + 4).toLong().and(0xff).shl(24))
                .or(get(index + 5).toLong().and(0xff).shl(16))
                .or(get(index + 6).toLong().and(0xff).shl(8))
                .or(get(index + 7).toLong().and(0xff))
        }

        inline fun <reified T : Any> create(
            id: String,
            noinline encoder: (T) -> ByteArray,
            noinline decoder: (ByteArray) -> T,
        ): MutableBagses {
            val md = MessageDigest.getInstance("sha256")
            md.update(id.toByteArray())
            md.update(T::class.java.name.toByteArray())
            val key = md.digest().copyOf(8).readLong()
            val bags = FilesBags(
                key = key,
                encoder = encoder,
                decoder = decoder,
            )
            return FinalBagses(map = mapOf(key to bags))
        }
    }
}
