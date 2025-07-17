package com.firmar.online.psc.util

import platform.Foundation.*

/**
 * Implementación iOS de Base64Utils
 */
actual object Base64Utils {
    /**
     * Codifica un array de bytes a Base64
     * 
     * @param bytes Array de bytes a codificar
     * @return String en formato Base64
     */
    actual fun encode(bytes: ByteArray): String {
        val nsData = bytes.toNSData()
        return nsData.base64EncodedStringWithOptions(0u) ?: ""
    }
    
    /**
     * Decodifica un string Base64 a un array de bytes
     * 
     * @param base64 String en formato Base64
     * @return Array de bytes decodificado
     */
    actual fun decode(base64: String): ByteArray {
        val nsData = NSData.create(base64EncodedString = base64, options = 0u) ?: return ByteArray(0)
        return nsData.toByteArray()
    }
    
    /**
     * Valida si un string está en formato Base64 válido
     * 
     * @param base64 String a validar
     * @return true si es un Base64 válido
     */
    actual fun isValid(base64: String): Boolean {
        val regex = NSRegularExpression.regularExpressionWithPattern(
            "^[A-Za-z0-9+/]*={0,2}$",
            options = 0u,
            error = null
        )
        val range = NSMakeRange(0u, base64.length.toULong())
        val matches = regex?.numberOfMatchesInString(base64, 0u, range) ?: 0
        return matches > 0 && base64.length % 4 == 0
    }
    
    // Extensiones privadas para conversión de tipos
    private fun ByteArray.toNSData(): NSData {
        return NSData.create(bytes = this.refTo(0), length = this.size.toULong())
    }
    
    private fun NSData.toByteArray(): ByteArray {
        val length = this.length.toInt()
        val result = ByteArray(length)
        this.getBytes(result.refTo(0), length.toULong())
        return result
    }
}