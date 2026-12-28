package org.stansamples.bagses

import org.stanjavax.bytes.readInt
import org.stanjavax.bytes.readLong
import org.stanjavax.bytes.readOrThrow
import org.stanjavax.bytes.skipOrThrow
import org.stanjavax.bytes.writeInt
import org.stanjavax.bytes.writeLong
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.time.Instant
import java.util.Random

internal class FilesBags<T : Any>(
    private val key: Long,
    private val encoder: (T) -> ByteArray,
    private val decoder: (ByteArray) -> T,
) : MutableBags<T> {
    private fun firstOrNull(
        src: InputStream,
        id: Long,
    ): Bag<T>? {
        val size = src.readInt()
        if (size < 0) TODO("size < 0")
        for (i in 0 until size) {
            if (src.readLong() == id) {
                val created = Instant.ofEpochMilli(src.readLong())
                val updated = Instant.ofEpochMilli(src.readLong())
                val value = decoder(ByteArray(src.readInt()).also(src::readOrThrow))
                return Bag(
                    created = created,
                    id = id,
                    updated = updated,
                    value = value,
                )
            }
            src.skipOrThrow(16)
            src.skipOrThrow(src.readInt())
        }
        return null
    }

    private fun getPointerOrNull(dir: File): Int? {
        val pointers = dir.resolve("pointers.bin")
        if (pointers.exists()) {
            pointers.inputStream().use { src ->
                for (i in 0 until src.readInt()) {
                    if (key == src.readLong()) {
                        return src.readInt()
                    }
                    src.skipOrThrow(4)
                }
            }
        }
        return null
    }

    override fun get(id: Long): Bag<T>? {
        val dir = File(System.getProperty("user.home")).resolve(".local/share/bagses")
        val pointer = getPointerOrNull(dir = dir) ?: 0
        val file = dir.resolve("${key}_${pointer}.bin")
        if (!file.exists()) return null
        return file.inputStream().use { src ->
            firstOrNull(src = src, id = id)
        }
    }

    private fun read(
        src: InputStream,
        dst: MutableList<Bag<T>>,
    ) {
        val size = src.readInt()
        if (size < 0) TODO("size < 0")
        repeat(size) {
            val id = src.readLong()
            val created = Instant.ofEpochMilli(src.readLong())
            val updated = Instant.ofEpochMilli(src.readLong())
            val value = decoder(ByteArray(src.readInt()).also(src::readOrThrow))
            val bag = Bag(
                created = created,
                id = id,
                updated = updated,
                value = value,
            )
            dst.add(bag)
        }
    }

    private fun write(
        src: List<Bag<T>>,
        dst: OutputStream,
    ) {
        dst.writeInt(src.size)
        src.forEach {
            dst.writeLong(it.id)
            dst.writeLong(it.created.toEpochMilli())
            dst.writeLong(it.updated.toEpochMilli())
            val bytes = encoder(it.value)
            dst.writeInt(bytes.size)
            dst.write(bytes)
        }
    }

    override fun add(value: T): Bag<T> {
        val dir = File(System.getProperty("user.home")).resolve(".local/share/bagses")
        val pointer = getPointerOrNull(dir = dir) ?: 0
        val file = dir.resolve("${key}_${pointer}.bin")
        val created = Instant.ofEpochMilli(System.currentTimeMillis())
        val bag = Bag(
            created = created,
            id = Random().nextLong(),
            updated = created,
            value = value,
        )
        val bags = mutableListOf<Bag<T>>()
        if (file.exists()) {
            file.inputStream().use { src ->
                read(src = src, dst = bags)
            }
        }
        bags.add(bag)
        file.outputStream().use { dst ->
            write(src = bags, dst = dst)
        }
        return bag
    }

    override fun delete(id: Long): Boolean {
        val dir = File(System.getProperty("user.home")).resolve(".local/share/bagses")
        val pointer = getPointerOrNull(dir = dir) ?: 0
        val file = dir.resolve("${key}_${pointer}.bin")
        val bags = mutableListOf<Bag<T>>()
        if (!file.exists()) return false
        file.inputStream().use { src ->
            read(src = src, dst = bags)
        }
        val index = bags.indexOfFirst { it.id == id }
        if (index < 0) return false
        bags.removeAt(index)
        file.outputStream().use { dst ->
            write(src = bags, dst = dst)
        }
        return true
    }

    override fun update(id: Long, value: T): Instant? {
        val dir = File(System.getProperty("user.home")).resolve(".local/share/bagses")
        val pointer = getPointerOrNull(dir = dir) ?: 0
        val file = dir.resolve("${key}_${pointer}.bin")
        val bags = mutableListOf<Bag<T>>()
        if (!file.exists()) return null
        file.inputStream().use { src ->
            read(src = src, dst = bags)
        }
        val index = bags.indexOfFirst { it.id == id }
        if (index < 0) return null
        val updated = Instant.ofEpochMilli(System.currentTimeMillis())
        bags[index] = Bag(
            created = bags[index].created,
            id = id,
            updated = updated,
            value = value,
        )
        file.outputStream().use { dst ->
            write(src = bags, dst = dst)
        }
        return updated
    }
}
