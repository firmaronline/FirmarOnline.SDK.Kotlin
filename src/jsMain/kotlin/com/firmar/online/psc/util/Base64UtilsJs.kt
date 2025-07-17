package com.firmar.online.psc.util

import kotlin.js.RegExp

/**
 * Implementación JavaScript de Base64Utils
 */
actual object Base64Utils {
    private val BASE64_REGEX = RegExp("^[A-Za-z0-9+/]*={0,2}$")
    
    /**
     * Codifica un array de bytes a Base64
     * 
     * @param bytes Array de bytes a codificar
     * @return String en formato Base64
     */
    actual fun encode(bytes: ByteArray): String {
        val uint8Array = bytes.toTypedArray().toUint8Array()
        val binary = uint8Array.toBase64Binary()
        return js("btoa(binary)") as String
    }
    
    /**
     * Decodifica un string Base64 a un array de bytes
     * 
     * @param base64 String en formato Base64
     * @return Array de bytes decodificado
     */
    actual fun decode(base64: String): ByteArray {
        val binary = js("atob(base64)") as String
        val bytes = binary.toUint8Array()
        return bytes.toByteArray()
    }
    
    /**
     * Valida si un string está en formato Base64 válido
     * 
     * @param base64 String a validar
     * @return true si es un Base64 válido
     */
    actual fun isValid(base64: String): Boolean {
        return BASE64_REGEX.test(base64) && base64.length % 4 == 0
    }
    
    // Extensiones privadas para conversión de tipos
    private fun Array<Byte>.toUint8Array(): dynamic {
        val array = js("new Uint8Array(this.length)")
        for (i in this.indices) {
            array[i] = this[i]
        }
        return array
    }
    
    private fun dynamic.toByteArray(): ByteArray {
        val length = this.length as Int
        val result = ByteArray(length)
        for (i in 0 until length) {
            result[i] = (this[i] as Int).toByte()
        }
        return result
    }
    
    private fun dynamic.toBase64Binary(): String {
        val length = this.length as Int
        val result = StringBuilder(length)
        for (i in 0 until length) {
            result.append(js("String.fromCharCode(this[i])") as String)
        }
        return result.toString()
    }
}