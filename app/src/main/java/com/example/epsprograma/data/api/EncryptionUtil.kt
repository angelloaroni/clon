package com.example.epsprograma.data.api

import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object EncryptionUtil {
    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    private const val KEY_SPEC = "AES"
    private const val IV_LENGTH = 16 // 16 bytes = 32 caracteres hex

    // 🔑 Clave tal cual está en tu .env del backend
    private const val ENCRYPTION_KEY = "12345678901234567890123456789012" 

    fun cifrarDatos(data: String): String {
        // Coincidir con la lógica del backend: Buffer.from(ENCRYPTION_KEY.padEnd(32, '0').substring(0, 32))
        val keyBytes = ENCRYPTION_KEY.padEnd(32, '0').take(32).toByteArray(Charsets.UTF_8)
        val keySpec = SecretKeySpec(keyBytes, KEY_SPEC)
        val cipher = Cipher.getInstance(ALGORITHM)
        
        val iv = ByteArray(IV_LENGTH).apply { java.security.SecureRandom().nextBytes(this) }
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, IvParameterSpec(iv))
        
        val encrypted = cipher.doFinal(data.toByteArray(Charsets.UTF_8))

        // El backend concatena ivHex + encryptedHex
        return byteArrayToHex(iv) + byteArrayToHex(encrypted)
    }

    fun descifrarDatos(encryptedText: String): String {
        val cleanText = encryptedText.trim().removeSurrounding("\"")
        
        val keyBytes = ENCRYPTION_KEY.padEnd(32, '0').take(32).toByteArray(Charsets.UTF_8)
        val keySpec = SecretKeySpec(keyBytes, KEY_SPEC)

        // En el backend: const ivHex = encryptedText.substring(0, 32)
        if (cleanText.length < 32) throw IllegalArgumentException("Texto cifrado demasiado corto")
        
        val ivHex = cleanText.substring(0, 32)
        val dataHex = cleanText.substring(32)

        val iv = hexToByteArray(ivHex)
        val encryptedData = hexToByteArray(dataHex)

        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.DECRYPT_MODE, keySpec, IvParameterSpec(iv))

        val decryptedBytes = cipher.doFinal(encryptedData)
        return String(decryptedBytes, Charsets.UTF_8)
    }

    private fun byteArrayToHex(ba: ByteArray): String {
        val sb = StringBuilder(ba.size * 2)
        for (b in ba) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }

    private fun hexToByteArray(hex: String): ByteArray {
        val len = hex.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(hex[i], 16) shl 4) + Character.digit(hex[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
}