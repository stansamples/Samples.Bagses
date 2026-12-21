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
    override fun get(id: Long): Bag<T>? {
        TODO("Not yet implemented")
    }

    private fun DataInput.readBytes(size: Int): ByteArray {
        val bytes = ByteArray(size)
        readFully(bytes)
        return bytes
    }

    private fun read(
        src: DataInput,
        dst: MutableList<Bag<T>>,
    ) {
        val size = src.readInt()
        if (size < 0) TODO("size < 0")
        repeat(size) {
            val bag = Bag(
                created = Instant.ofEpochMilli(src.readLong()),
                id = src.readLong(),
                updated = Instant.ofEpochMilli(src.readLong()),
                value = decoder(src.readBytes(src.readInt())),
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
            dst.writeLong(it.created.toEpochMilli())
            dst.writeLong(it.id)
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
        TODO("Not yet implemented")
    }

    override fun update(id: Long, value: T): Instant? {
        TODO("Not yet implemented")
    }
}
