package com.firmar.online.psc.util

import java.util.Base64
import java.util.regex.Pattern

/**
 * Implementación JVM de Base64Utils
 */
actual object Base64Utils {
    private val BASE64_PATTERN = Pattern.compile("^[A-Za-z0-9+/]*={0,2}$")
    
    /**
     * Codifica un array de bytes a Base64
     * 
     * @param bytes Array de bytes a codificar
     * @return String en formato Base64
     */
    actual fun encode(bytes: ByteArray): String {
        return Base64.getEncoder().encodeToString(bytes)
    }
    
    /**
     * Decodifica un string Base64 a un array de bytes
     * 
     * @param base64 String en formato Base64
     * @return Array de bytes decodificado
     */
    actual fun decode(base64: String): ByteArray {
        return Base64.getDecoder().decode(base64)
    }
    
    /**
     * Valida si un string está en formato Base64 válido
     * 
     * @param base64 String a validar
     * @return true si es un Base64 válido
     */
    actual fun isValid(base64: String): Boolean {
        return BASE64_PATTERN.matcher(base64).matches() && base64.length % 4 == 0
    }
}