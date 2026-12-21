package org.stansamples.bagses

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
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

    private fun OutputStream.writeBytes(value: Int) {
        write(value.shr(24))
        write(value.shr(16))
        write(value.shr(8))
        write(value)
    }

    private fun OutputStream.writeBytes(value: Long) {
        write(value.shr(56).toInt())
        write(value.shr(48).toInt())
        write(value.shr(40).toInt())
        write(value.shr(32).toInt())
        write(value.shr(24).toInt())
        write(value.shr(16).toInt())
        write(value.shr(8).toInt())
        write(value.toInt())
    }

    private fun InputStream.readInt(): Int {
        return read().and(0xff).shl(24)
            .or(read().and(0xff).shl(16))
            .or(read().and(0xff).shl(8))
            .or(read().and(0xff))
    }

    private fun InputStream.readLong(): Long {
        return read().toLong().and(0xff).shl(56)
            .or(read().toLong().and(0xff).shl(48))
            .or(read().toLong().and(0xff).shl(40))
            .or(read().toLong().and(0xff).shl(32))
            .or(read().toLong().and(0xff).shl(24))
            .or(read().toLong().and(0xff).shl(16))
            .or(read().toLong().and(0xff).shl(8))
            .or(read().toLong().and(0xff))
    }

    private fun InputStream.readBytes(size: Int): ByteArray {
        val bytes = ByteArray(size)
        read(bytes)
        return bytes
    }

    private fun read(
        stream: InputStream,
    ): List<Bag<T>> {
        return (0 until stream.readInt()).map { _ ->
            Bag(
                created = Instant.ofEpochMilli(stream.readLong()),
                id = stream.readLong(),
                updated = Instant.ofEpochMilli(stream.readLong()),
                value = decoder(stream.readBytes(stream.readInt())),
            )
        }
    }

    private fun write(
        stream: OutputStream,
        bags: List<Bag<T>>,
    ) {
        stream.writeBytes(bags.size)
        bags.forEach { bag ->
            stream.writeBytes(bag.created.toEpochMilli())
            stream.writeBytes(bag.id)
            stream.writeBytes(bag.updated.toEpochMilli())
            val bytes = encoder(bag.value)
            stream.writeBytes(bytes.size)
            stream.write(bytes)
        }
    }

    override fun add(value: T): Bag<T> {
        val dir = File(System.getProperty("user.home")).resolve(".local/share/bagses")
        if (!dir.exists()) check(dir.mkdirs())
        val file = dir.resolve("${type.name}.bin")
        if (!file.exists()) {
            FileOutputStream(file).use { it.writeBytes(0 as Int) }
        }
        val created = Instant.ofEpochMilli(System.currentTimeMillis())
        val bag = Bag(
            created = created,
            id = Random().nextLong(),
            updated = created,
            value = value,
        )
        val bags = read(stream = FileInputStream(file))
        write(stream = FileOutputStream(file), bags = bags + bag)
        return bag
    }

    override fun delete(id: Long): Boolean {
        TODO("Not yet implemented")
    }

    override fun update(id: Long, value: T): Instant? {
        TODO("Not yet implemented")
    }
}
