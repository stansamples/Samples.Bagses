package org.stansamples.bagses

import java.io.DataInput
import java.io.DataInputStream
import java.io.DataOutput
import java.io.DataOutputStream
import java.io.File
import java.time.Instant
import java.util.Random

internal class FilesBags<T : Any>(
    private val type: Class<T>,
    private val encoder: (T) -> ByteArray,
    private val decoder: (ByteArray) -> T,
) : MutableBags<T> {
    private fun DataInput.readFully(size: Int): ByteArray {
        val bytes = ByteArray(size)
        readFully(bytes)
        return bytes
    }

    private fun DataInput.skipFully(size: Int) {
        if (size < 0) TODO()
        var remaining = size
        while (remaining > 0) {
            remaining -= skipBytes(remaining - 1)
            readByte()
            remaining -= 1
        }
    }

    private fun firstOrNull(
        src: DataInput,
        id: Long,
    ): Bag<T>? {
        val size = src.readInt()
        if (size < 0) TODO("size < 0")
        for (i in 0 until size) {
            if (src.readLong() == id) {
                val created = Instant.ofEpochMilli(src.readLong())
                val updated = Instant.ofEpochMilli(src.readLong())
                val value = decoder(src.readFully(src.readInt()))
                return Bag(
                    created = created,
                    id = id,
                    updated = updated,
                    value = value,
                )
            }
            src.skipFully(16)
            src.skipFully(src.readInt())
        }
        return null
    }

    override fun get(id: Long): Bag<T>? {
        val dir = File(System.getProperty("user.home")).resolve(".local/share/bagses")
        val file = dir.resolve("${type.name}.bin")
        if (!file.exists()) return null
        return DataInputStream(file.inputStream()).use { src ->
            firstOrNull(src = src, id = id)
        }
    }

    private fun read(
        src: DataInput,
        dst: MutableList<Bag<T>>,
    ) {
        val size = src.readInt()
        if (size < 0) TODO("size < 0")
        repeat(size) {
            val id = src.readLong()
            val created = Instant.ofEpochMilli(src.readLong())
            val updated = Instant.ofEpochMilli(src.readLong())
            val value = decoder(src.readFully(src.readInt()))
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
        dst: DataOutput,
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
        if (!dir.exists()) check(dir.mkdirs())
        val file = dir.resolve("${type.name}.bin")
        val created = Instant.ofEpochMilli(System.currentTimeMillis())
        val bag = Bag(
            created = created,
            id = Random().nextLong(),
            updated = created,
            value = value,
        )
        val bags = mutableListOf<Bag<T>>()
        if (file.exists()) {
            DataInputStream(file.inputStream()).use { src ->
                read(src = src, dst = bags)
            }
        }
        bags.add(bag)
        DataOutputStream(file.outputStream()).use { dst ->
            write(src = bags, dst = dst)
        }
        return bag
    }

    override fun delete(id: Long): Boolean {
        val dir = File(System.getProperty("user.home")).resolve(".local/share/bagses")
        val file = dir.resolve("${type.name}.bin")
        val bags = mutableListOf<Bag<T>>()
        if (!file.exists()) return false
        DataInputStream(file.inputStream()).use { src ->
            read(src = src, dst = bags)
        }
        val index = bags.indexOfFirst { it.id == id }
        if (index < 0) return false
        bags.removeAt(index)
        DataOutputStream(file.outputStream()).use { dst ->
            write(src = bags, dst = dst)
        }
        return true
    }

    override fun update(id: Long, value: T): Instant? {
        val dir = File(System.getProperty("user.home")).resolve(".local/share/bagses")
        val file = dir.resolve("${type.name}.bin")
        val bags = mutableListOf<Bag<T>>()
        if (!file.exists()) return null
        DataInputStream(file.inputStream()).use { src ->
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
        DataOutputStream(file.outputStream()).use { dst ->
            write(src = bags, dst = dst)
        }
        return updated
    }
}
