package ph.pdseasy.backup

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.text.Normalizer
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

enum class Problem(val message: String) {
    NOT_A_BACKUP("This file is not a PDS Easy PH backup."),
    NEWER_VERSION("This backup was made by a newer version of the app. Update the app first."),
    WRONG_PASSWORD_OR_DAMAGED("Wrong password, or the file is damaged."),
    DAMAGED("This backup is damaged. Nothing was restored."),
    TOO_LARGE("The profiles and photos are too large for one backup."),
    PHOTO("A profile photo is missing or too large. Start the backup again."),
}

class BackupException(val problem: Problem, cause: Throwable? = null) : Exception(problem.message, cause)

/**
 * File layout, version 1. All numbers are big-endian.
 *
 *     header  magic "PDSEZBAK" (8) | container version (2) | KDF id (1) | iterations (4) | salt (32) | nonce prefix (8)
 *     record  length (4) | AES-256-GCM ciphertext and tag
 *
 * Record 0 is the manifest, records 1..n are the photos. Each record's nonce is the prefix and its number,
 * and its additional authenticated data is the header and its number.
 */
object BackupContainer {
    val MAGIC = "PDSEZBAK".toByteArray(Charsets.US_ASCII)
    const val VERSION = 1
    const val KDF_PBKDF2_SHA256 = 1
    const val ITERATIONS = 600_000
    const val MAX_ITERATIONS = 5_000_000
    const val SALT_BYTES = 32
    const val PREFIX_BYTES = 8
    const val TAG_BYTES = 16
    const val HEADER_BYTES = 8 + 2 + 1 + 4 + SALT_BYTES + PREFIX_BYTES
    const val MIN_PASSWORD_LENGTH = 10

    /** The same characters typed on another phone must give the same key. */
    fun normalize(password: String): String = Normalizer.normalize(password, Normalizer.Form.NFC)

    fun isLongEnough(password: String) =
        normalize(password).let { it.codePointCount(0, it.length) >= MIN_PASSWORD_LENGTH }

    fun deriveKey(password: String, salt: ByteArray, iterations: Int): SecretKey {
        val spec = PBEKeySpec(normalize(password).toCharArray(), salt, iterations, 256)
        try {
            val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            return SecretKeySpec(bytes, "AES").also { bytes.fill(0) }
        } finally {
            spec.clearPassword()
        }
    }

    private fun crypt(mode: Int, key: SecretKey, header: ByteArray, number: Int, data: ByteArray): ByteArray {
        val index = ByteBuffer.allocate(4).putInt(number).array()
        val nonce = header.copyOfRange(HEADER_BYTES - PREFIX_BYTES, HEADER_BYTES) + index
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(mode, key, GCMParameterSpec(TAG_BYTES * 8, nonce))
        cipher.updateAAD(header)
        cipher.updateAAD(index)
        return cipher.doFinal(data)
    }

    /** Writes a new backup with a new random salt and nonce prefix. */
    class Writer(out: OutputStream, password: String) {
        private val data = DataOutputStream(out)
        private val header: ByteArray
        private val key: SecretKey
        private var number = 0

        init {
            val random = SecureRandom()
            val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
            val prefix = ByteArray(PREFIX_BYTES).also(random::nextBytes)
            header = ByteBuffer.allocate(HEADER_BYTES).put(MAGIC).putShort(VERSION.toShort())
                .put(KDF_PBKDF2_SHA256.toByte()).putInt(ITERATIONS).put(salt).put(prefix).array()
            key = deriveKey(password, salt, ITERATIONS)
            data.write(header)
        }

        fun write(plain: ByteArray) {
            val sealed = crypt(Cipher.ENCRYPT_MODE, key, header, number++, plain)
            data.writeInt(sealed.size)
            data.write(sealed)
        }

        fun finish() = data.flush()
    }

    /** Reads an untrusted file: every size is checked before memory is set aside for it. */
    class Reader(input: InputStream, keyFor: (salt: ByteArray, iterations: Int) -> SecretKey) {
        private val data = DataInputStream(input)
        private val header = ByteArray(HEADER_BYTES)
        private val key: SecretKey
        private var number = 0

        init {
            val start = ByteArray(MAGIC.size)
            try {
                data.readFully(start)
            } catch (e: EOFException) {
                throw BackupException(Problem.NOT_A_BACKUP, e)
            }
            if (!start.contentEquals(MAGIC)) throw BackupException(Problem.NOT_A_BACKUP)
            start.copyInto(header)
            readFully(header, MAGIC.size, HEADER_BYTES - MAGIC.size)
            val fields = ByteBuffer.wrap(header, MAGIC.size, HEADER_BYTES - MAGIC.size)
            val version = fields.short.toInt()
            if (version > VERSION) throw BackupException(Problem.NEWER_VERSION)
            if (version != VERSION) throw BackupException(Problem.DAMAGED)
            if (fields.get().toInt() != KDF_PBKDF2_SHA256) throw BackupException(Problem.NEWER_VERSION)
            val iterations = fields.int
            if (iterations !in ITERATIONS..MAX_ITERATIONS) throw BackupException(Problem.DAMAGED)
            val salt = ByteArray(SALT_BYTES).also { fields.get(it) }
            key = keyFor(salt, iterations)
        }

        private fun readFully(into: ByteArray, from: Int = 0, count: Int = into.size) {
            try {
                data.readFully(into, from, count)
            } catch (e: EOFException) {
                throw BackupException(Problem.DAMAGED, e)
            }
        }

        fun next(maxPlainBytes: Int): ByteArray {
            val length = ByteArray(4).also { readFully(it) }.let { ByteBuffer.wrap(it).int }
            if (length < TAG_BYTES || length > maxPlainBytes + TAG_BYTES) throw BackupException(Problem.DAMAGED)
            val sealed = ByteArray(length).also { readFully(it) }
            return try {
                crypt(Cipher.DECRYPT_MODE, key, header, number, sealed).also { number++ }
            } catch (e: GeneralSecurityException) {
                // Only the first record can fail because of the password.
                throw BackupException(if (number == 0) Problem.WRONG_PASSWORD_OR_DAMAGED else Problem.DAMAGED, e)
            }
        }

        fun requireEnd() {
            if (data.read() != -1) throw BackupException(Problem.DAMAGED)
        }
    }
}
