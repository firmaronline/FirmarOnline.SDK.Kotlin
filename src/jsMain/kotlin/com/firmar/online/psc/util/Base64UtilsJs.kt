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
        // Usar la API de JS para codificar a Base64
        val uint8Array = js("new Uint8Array(bytes.length)")
        for (i in bytes.indices) {
            uint8Array[i] = bytes[i]
        }
        
        // Convertir a string binario
        val binary = StringBuilder()
        val len = js("uint8Array.length") as Int
        for (i in 0 until len) {
            val char = js("String.fromCharCode(uint8Array[i])") as String
            binary.append(char)
        }
        
        // Codificar a Base64
        return js("btoa(binary.toString())") as String
    }
    
    /**
     * Decodifica un string Base64 a un array de bytes
     * 
     * @param base64 String en formato Base64
     * @return Array de bytes decodificado
     */
    actual fun decode(base64: String): ByteArray {
        // Decodificar de Base64 a string binario
        val binary = js("atob(base64)") as String
        
        // Convertir a ByteArray
        val bytes = ByteArray(binary.length)
        for (i in binary.indices) {
            bytes[i] = binary[i].code.toByte()
        }
        
        return bytes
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
}